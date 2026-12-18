package com.voice.admin.web.system;

import com.voice.admin.module.system.model.request.AdminLoginLogQuery;
import com.voice.admin.module.system.model.request.AdminOperationLogQuery;
import com.voice.admin.module.system.model.response.AdminLoginLogVO;
import com.voice.admin.module.system.model.response.AdminOperationLogVO;
import com.voice.admin.system.RequirePermission;
import com.voice.admin.system.service.AdminLogService;
import com.voice.common.api.ApiResponse;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录日志和操作日志。只追加，不提供修改和删除。
 *
 * @author scx
 */
@Tag(name = "后台日志")
@RestController
@RequestMapping("/system/logs")
public class AdminLogController {
    /** 登录日志和操作日志。 */
    @Resource
    private AdminLogService logs;

    /**
     * 登录成功和失败都在这里。
     */
    @Operation(summary = "登录日志")
    @RequirePermission("system:login-log:list")
    @GetMapping("/login")
    public ApiResponse<OffsetPage<AdminLoginLogVO>> login(@ParameterObject AdminLoginLogQuery query) {
        return ApiResponse.ok(logs.loginLogs(query), RequestIds.current());
    }

    /**
     * 操作日志。密码和 Token 已脱敏。
     */
    @Operation(summary = "操作日志")
    @RequirePermission("system:operation-log:list")
    @GetMapping("/operation")
    public ApiResponse<OffsetPage<AdminOperationLogVO>> operation(@ParameterObject AdminOperationLogQuery query) {
        return ApiResponse.ok(logs.operationLogs(query), RequestIds.current());
    }
}
