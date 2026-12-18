package com.voice.admin.system.service;

import com.voice.admin.module.system.model.request.AdminLoginLogQuery;
import com.voice.admin.module.system.model.request.AdminOperationLogQuery;
import com.voice.admin.module.system.model.response.AdminLoginLogVO;
import com.voice.admin.module.system.model.response.AdminOperationLogVO;
import com.voice.admin.system.model.AdminOperationLogCommand;
import com.voice.common.api.OffsetPage;

/**
 * 登录日志和操作日志。
 *
 * @author scx
 */
public interface AdminLogService {
    /**
     * 分页查询登录日志。成功和失败都包含。
     *
     * @param query 账号、IP、状态、时间和分页
     * @return 当前页
     */
    OffsetPage<AdminLoginLogVO> loginLogs(AdminLoginLogQuery query);

    /**
     * 分页查询操作日志。
     *
     * @param query 操作人、模块、结果、时间和分页
     * @return 当前页
     */
    OffsetPage<AdminOperationLogVO> operationLogs(AdminOperationLogQuery query);

    /**
     * 写入一条操作日志。密码和 Token 由调用方脱敏。
     *
     * @param command 日志内容
     */
    void operation(AdminOperationLogCommand command);
}
