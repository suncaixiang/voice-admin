package com.voice.admin.web.system;

import com.voice.admin.module.system.model.request.AdminIdsDTO;
import com.voice.admin.module.system.model.request.AdminResetPasswordDTO;
import com.voice.admin.module.system.model.request.AdminStatusDTO;
import com.voice.admin.module.system.model.request.AdminUserPageQuery;
import com.voice.admin.module.system.model.request.AdminUserSaveDTO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.RequirePermission;
import com.voice.admin.system.service.AdminUserService;
import com.voice.common.api.ApiResponse;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台账号。
 *
 * @author scx
 */
@Tag(name = "后台账号")
@RestController
@RequestMapping("/system/users")
public class AdminUserController {
    /** 后台账号。 */
    @Resource
    private AdminUserService users;

    /**
     * 分页查询账号。
     */
    @Operation(summary = "账号列表")
    @RequirePermission("system:user:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminUserVO>> page(@ParameterObject AdminUserPageQuery query) {
        return ApiResponse.ok(users.page(query), RequestIds.current());
    }

    /**
     * 账号详情，包含角色。
     */
    @Operation(summary = "账号详情")
    @RequirePermission("system:user:list")
    @GetMapping("/{id}/detail")
    public ApiResponse<AdminUserVO> get(@PathVariable long id) {
        return ApiResponse.ok(users.detail(id), RequestIds.current());
    }

    /**
     * 新建账号。
     */
    @Operation(summary = "新建账号")
    @RequirePermission("system:user:create")
    @AdminOperation(module = "账号", type = AdminOperationType.CREATE, description = "新建账号")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminUserSaveDTO request) {
        long id = users.create(request, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(id, RequestIds.current());
    }

    /**
     * 修改姓名和备注。
     */
    @Operation(summary = "编辑账号")
    @RequirePermission("system:user:update")
    @AdminOperation(module = "账号", type = AdminOperationType.UPDATE, description = "编辑账号")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminUserSaveDTO request) {
        users.update(id, request, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 启用或停用。停用后该账号的 Token 全部失效。
     */
    @Operation(summary = "启用或停用账号")
    @RequirePermission("system:user:change-status")
    @AdminOperation(module = "账号", type = AdminOperationType.UPDATE, description = "修改账号状态")
    @PostMapping("/{id}/status")
    public ApiResponse<Void> status(@PathVariable long id, @Valid @RequestBody AdminStatusDTO request) {
        users.changeStatus(id, request.getStatus(), AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 逻辑删除账号，并作废 Token。
     */
    @Operation(summary = "删除账号")
    @RequirePermission("system:user:delete")
    @AdminOperation(module = "账号", type = AdminOperationType.DELETE, description = "删除账号")
    @PostMapping("/{id}/delete")
    public ApiResponse<Void> delete(@PathVariable long id) {
        users.delete(id, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 按整组替换角色。
     */
    @Operation(summary = "分配角色")
    @RequirePermission("system:user:assign-role")
    @AdminOperation(module = "账号", type = AdminOperationType.UPDATE, description = "分配角色")
    @PostMapping("/{id}/roles")
    public ApiResponse<Void> roles(@PathVariable long id, @RequestBody(required = false) AdminIdsDTO request) {
        users.assignRoles(id, request == null || request.getIds() == null ? List.of() : request.getIds(), AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 重置密码。该账号需要重新登录并修改密码。
     */
    @Operation(summary = "重置密码")
    @RequirePermission("system:user:reset-password")
    @AdminOperation(module = "账号", type = AdminOperationType.UPDATE, description = "重置密码")
    @PostMapping("/{id}/password")
    public ApiResponse<Void> reset(@PathVariable long id, @Valid @RequestBody AdminResetPasswordDTO request) {
        users.resetPassword(id, request.getPassword(), AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 查看账号角色。
     */
    @Operation(summary = "账号角色")
    @RequirePermission("system:user:list")
    @GetMapping("/{id}/role-list")
    public ApiResponse<List<AdminRoleVO>> roleList(@PathVariable long id) {
        return ApiResponse.ok(users.roles(id), RequestIds.current());
    }
}
