package com.voice.admin.web.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.admin.auth.AdminSessions;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminStatus;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.admin.system.service.AdminMenuService;
import com.voice.admin.system.service.AdminUserService;
import com.voice.common.api.ApiResponse;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.common.security.BearerTokens;
import com.voice.infrastructure.web.RequestIds;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 健康检查和登录放行。其他接口校验 Token，成功响应后把有效期重新算成 2 小时。
 *
 * @author scx
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class AdminAuthFilter extends OncePerRequestFilter {
    /** 后台 Token。 */
    @Resource
    private AdminSessions sessions;
    /** 后台账号。 */
    @Resource
    private AdminUserService users;
    /** 账号权限。 */
    @Resource
    private AdminMenuService menus;
    /** 未登录时的 JSON 响应。 */
    @Resource
    private ObjectMapper json;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 健康检查、登录和文档没有 Token，不能走后面的鉴权。
        if (open(path(request))) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            AdminContext.Session session = authenticate(request);
            // 重置后的账号只能改密、看自己的资料或退出，其他接口会继续用临时口令。
            if (session.mustChangePassword() && !passwordGate(path(request))) {
                throw new BizException(ErrorCode.FORBIDDEN, "请先修改密码");
            }
            AdminContext.set(session);
            try {
                filterChain.doFilter(request, response);
            } finally {
                // 线程会复用。请求结束必须清掉登录人，避免串到下一个请求。
                AdminContext.clear();
            }
            // 失败响应不续期，避免错误请求把 2 小时窗口往后推。
            if (response.getStatus() < 400) {
                sessions.renew(session.userId(), session.tokenHash());
            }
        } catch (BizException ex) {
            write(response, ex.errorCode(), ex.getMessage());
        }
    }

    private AdminContext.Session authenticate(HttpServletRequest request) {
        String token = bearer(request.getHeader("Authorization"));
        AdminSessions.Principal principal = sessions.authenticate(token);
        SysUserDO user = users.get(principal.userId());
        // 即使 Redis 尚未自然过期，数据库撤销版本也立即阻止旧令牌。
        principal.requireVersion(user.getAuthVersion());
        // Token 可能还在 Redis 里。停用后的下一次请求就要拒绝，不能等键过期。
        if (!AdminStatus.ENABLED.matches(user.getStatus())) {
            throw new BizException(ErrorCode.FORBIDDEN, "账号已停用");
        }
        // 重置标记不是 1 就不强制改密。空值按普通会话。
        return new AdminContext.Session(user.getId(), user.getUsername(), principal.tokenHash(),
                user.getMustChangePassword() != null && user.getMustChangePassword() == 1,
                users.enabledProtected(user.getId()), menus.permissionsOf(user.getId(), user.getPermissionVersion()));
    }

    /**
     * 没有 Authorization 是未携带凭证。格式不对按凭证无效处理。
     */
    static String bearer(String header) {
        String token = BearerTokens.parse(header);
        // 两端沿用相同错误码，登录态及续期仍由各自的过滤器管理。
        if (token == null) {
            throw new BizException(ErrorCode.TOKEN_MISSING);
        }
        if (token.isEmpty()) {
            throw new BizException(ErrorCode.ACCESS_TOKEN_INVALID_OR_EXPIRED);
        }
        return token;
    }

    static boolean passwordGate(String path) {
        // 改密、退出和个人资料必须在强制改密期间仍可访问，否则账号出不去。
        return "/auth/password".equals(path) || "/auth/logout".equals(path) || "/auth/profile".equals(path);
    }

    static String path(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        // 服务挂在 /admin 下。白名单比的是去掉上下文之后的路径。
        if (context != null && !context.isEmpty() && uri.startsWith(context)) {
            uri = uri.substring(context.length());
        }
        // 尾部斜杠会对不上 /auth/login 这类精确路径。
        if (uri.length() > 1 && uri.endsWith("/")) {
            uri = uri.substring(0, uri.length() - 1);
        }
        return uri;
    }

    static boolean open(String path) {
        // 健康检查和登录还没有 Token。文档和静态资源不进业务数据。
        return "/health".equals(path)
                || "/auth/login".equals(path)
                || "/doc.html".equals(path)
                || "/favicon.ico".equals(path)
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/webjars/");
    }

    private void write(HttpServletResponse response, ErrorCode code, String message) throws IOException {
        // 响应已经开始写出时再写 JSON 会把正文拼坏。
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(code.httpStatus().value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // 登录失败的响应不能被浏览器或中间层缓存。
        response.setHeader("Cache-Control", "no-store");
        json.writeValue(response.getWriter(), ApiResponse.fail(code.code(), message, RequestIds.current()));
    }
}
