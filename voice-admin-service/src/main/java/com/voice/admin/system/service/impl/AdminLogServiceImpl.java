package com.voice.admin.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.module.system.model.request.AdminLoginLogQuery;
import com.voice.admin.module.system.model.request.AdminOperationLogQuery;
import com.voice.admin.module.system.model.response.AdminLoginLogVO;
import com.voice.admin.module.system.model.response.AdminOperationLogVO;
import com.voice.common.bean.ObjectUtils;
import com.voice.admin.system.model.AdminOperationLogCommand;
import com.voice.admin.system.model.SysLoginLogQuery;
import com.voice.admin.system.model.SysOperationLogQuery;
import com.voice.admin.support.AdminMasks;
import com.voice.admin.system.dao.SysLoginLogMapper;
import com.voice.admin.system.dao.SysOperationLogMapper;
import com.voice.admin.system.dataobject.SysLoginLogDO;
import com.voice.admin.system.dataobject.SysOperationLogDO;
import com.voice.admin.system.service.AdminLogService;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageQuery;
import com.voice.common.text.AppClock;
import com.voice.common.text.Texts;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 登录日志和操作日志。
 *
 * @author scx
 */
@Service
public class AdminLogServiceImpl implements AdminLogService {
    /** 登录日志表。 */
    @Resource
    private SysLoginLogMapper loginLogs;
    /** 操作日志表。 */
    @Resource
    private SysOperationLogMapper operationLogs;

    @Override
    public OffsetPage<AdminLoginLogVO> loginLogs(AdminLoginLogQuery query) {
        int pageNo = PageQuery.page(query.getPage());
        int pageSize = PageQuery.size(query.getSize());
        SysLoginLogQuery condition = query.clone(SysLoginLogQuery.class);
        // 账号按去掉通配符后的字面量查。空 IP、空状态不进条件，避免把空串当成精确匹配。
        condition.setUsername(Texts.like(query.getUsername()));
        condition.setLoginIp(Texts.blankToNull(query.getLoginIp()));
        condition.setStatus(Texts.blankToNull(query.getStatus()));
        Page<SysLoginLogDO> result = loginLogs.page(new Page<>(pageNo, pageSize), condition);
        return new OffsetPage<>(ObjectUtils.convertList(result.getRecords(), AdminLoginLogVO.class), result.getTotal(), pageNo, pageSize);
    }

    @Override
    public OffsetPage<AdminOperationLogVO> operationLogs(AdminOperationLogQuery query) {
        int pageNo = PageQuery.page(query.getPage());
        int pageSize = PageQuery.size(query.getSize());
        SysOperationLogQuery condition = query.clone(SysOperationLogQuery.class);
        // 账号按去掉通配符后的字面量查。空模块、空结果不进条件。
        condition.setUsername(Texts.like(query.getUsername()));
        condition.setModule(Texts.blankToNull(query.getModule()));
        condition.setResult(Texts.blankToNull(query.getResult()));
        Page<SysOperationLogDO> result = operationLogs.page(new Page<>(pageNo, pageSize), condition);
        return new OffsetPage<>(ObjectUtils.convertList(result.getRecords(), AdminOperationLogVO.class), result.getTotal(), pageNo, pageSize);
    }

    @Override
    public void operation(AdminOperationLogCommand command) {
        // 同名审计字段来自服务端切面，异名、脱敏和截断字段仍需单独处理。
        SysOperationLogDO row = command.clone(SysOperationLogDO.class);
        // 操作者名列不允许空。拿不到登录名时记空串。
        row.setOperatorUsername(command.getUsername() == null ? "" : command.getUsername());
        row.setOperationType(command.getType());
        // 方法和路径列不允许空。切面拿不到请求时记空串。
        row.setHttpMethod(command.getHttpMethod() == null ? "" : command.getHttpMethod());
        row.setRequestUri(command.getUri() == null ? "" : command.getUri());
        // 操作日志会留下请求快照，明文口令和 Token 不能进表。
        row.setBeforeData(AdminMasks.mask(command.getBeforeData()));
        row.setAfterData(AdminMasks.mask(command.getAfterData()));
        row.setClientIp(command.getIp());
        row.setFailureReason(cut(command.getFailureReason()));
        row.setOperatedAt(AppClock.now());
        operationLogs.insert(row);
    }

    /** 将可选错误信息限制在数据库列允许的长度内。 */
    private static String cut(String value) {
        // 成功时没有失败原因，列允许空。
        if (value == null) {
            return null;
        }
        // 失败原因列最长 255。超长会让整行操作日志写不进去。
        return value.length() <= 255 ? value : value.substring(0, 255);
    }
}
