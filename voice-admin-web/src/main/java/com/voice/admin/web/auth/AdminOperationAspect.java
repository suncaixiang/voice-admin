package com.voice.admin.web.auth;

import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminLogResult;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.model.AdminOperationLogCommand;
import com.voice.admin.system.service.AdminLogService;
import com.voice.infrastructure.web.ClientAddresses;
import com.voice.infrastructure.web.RequestIds;
import com.voice.infrastructure.config.VoiceProperties;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 业务方法返回后记成功，抛错时记失败。日志写入发生在业务事务结束之后。
 *
 * @author scx
 */
@Aspect
@Component
public class AdminOperationAspect {
    private static final Logger log = LoggerFactory.getLogger(AdminOperationAspect.class);
    /** 每实例的审计失败累计值，便于根据告警检查日志缺口。 */
    private final java.util.concurrent.atomic.LongAdder failures = new java.util.concurrent.atomic.LongAdder();
    /** 操作日志。 */
    @Resource
    private AdminLogService logs;
    /** 是否信任转发头里的客户端 IP。 */
    @Resource
    private VoiceProperties properties;

    @Around("@annotation(operation)")
    public Object around(ProceedingJoinPoint point, AdminOperation operation) throws Throwable {
        long started = System.nanoTime();
        try {
            Object result = point.proceed();
            write(operation, AdminLogResult.SUCCESS, null, elapsed(started));
            return result;
        } catch (Throwable ex) {
            // 失败也留日志。异常继续抛，交给统一错误响应。
            write(operation, AdminLogResult.FAILURE, ex.getMessage(), elapsed(started));
            throw ex;
        }
    }

    private void write(AdminOperation operation, AdminLogResult result, String reason, int elapsed) {
        AdminAudit.Snapshot snapshot = AdminAudit.take();
        try {
            AdminContext.Session session = AdminContext.require();
            HttpServletRequest request = currentRequest();
            AdminOperationLogCommand command = new AdminOperationLogCommand();
            command.setOperatorId(session.userId());
            command.setUsername(session.username());
            command.setModule(operation.module());
            command.setType(operation.type().name());
            command.setDescription(operation.description());
            // 业务没记快照时对象和前后数据留空，不编一段空对象。
            command.setTargetId(snapshot == null ? null : snapshot.targetId());
            // 方法和路径列不允许空。切面拿不到请求时记空串。
            command.setHttpMethod(request == null ? "" : request.getMethod());
            command.setUri(request == null ? "" : request.getRequestURI());
            command.setRequestId(RequestIds.current());
            command.setBeforeData(snapshot == null ? null : snapshot.beforeData());
            command.setAfterData(snapshot == null ? null : snapshot.afterData());
            command.setIp(request == null ? "" : ClientAddresses.clientIp(request, properties.getSecurity().isTrustForwarded()));
            command.setResult(result.name());
            command.setFailureReason(reason);
            command.setElapsedMillis(elapsed);
            logs.operation(command);
        } catch (RuntimeException ex) {
            // 日志写失败不能把已经完成的业务改成失败。
            // 运营库不可用时保留排查线索，不打印请求内容或重放已提交的用户库操作。
            failures.increment();
            log.warn("运营审计写入失败 requestId={} module={} action={} target={} failures={} error={}",
                    RequestIds.current(), operation.module(), operation.type(),
                    snapshot == null ? null : snapshot.targetId(), failures.sum(), ex.getClass().getSimpleName());
        }
    }

    private static HttpServletRequest currentRequest() {
        // 不在一次 HTTP 请求里时没有方法和路径可记。
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        return attributes.getRequest();
    }

    private static int elapsed(long started) {
        // 操作日志的耗时是 int。超长请求封顶，避免纳秒差溢出。
        return (int) Math.min(Integer.MAX_VALUE, (System.nanoTime() - started) / 1_000_000L);
    }
}
