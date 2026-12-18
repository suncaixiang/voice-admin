package com.voice.admin.web.system;

import com.voice.admin.module.system.model.request.AdminIdsDTO;
import com.voice.admin.module.system.model.request.AdminRolePageQuery;
import com.voice.admin.module.system.model.request.AdminRoleSaveDTO;
import com.voice.admin.module.system.model.request.AdminStatusDTO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.RequirePermission;
import com.voice.admin.system.service.AdminRoleService;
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
 * 后台角色。
 *
 * @author scx
 */
@Tag(name = "后台角色")
@RestController
@RequestMapping("/system/roles")
public class AdminRoleController {
    /** 后台角色。 */
    @Resource
    private AdminRoleService roles;

    /**
     * 分页查询角色。
     */
    @Operation(summary = "角色列表")
    @RequirePermission("system:role:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminRoleVO>> page(@ParameterObject AdminRolePageQuery query) {
        return ApiResponse.ok(roles.page(query), RequestIds.current());
    }

    /**
     * 角色详情。
     */
    @Operation(summary = "角色详情")
    @RequirePermission("system:role:list")
    @GetMapping("/{id}/detail")
    public ApiResponse<AdminRoleVO> get(@PathVariable long id) {
        return ApiResponse.ok(roles.get(id), RequestIds.current());
    }

    /**
     * 新建角色。角色编码创建后不再修改。
     */
    @Operation(summary = "新建角色")
    @RequirePermission("system:role:create")
    @AdminOperation(module = "角色", type = AdminOperationType.CREATE, description = "新建角色")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminRoleSaveDTO request) {
        long id = roles.create(request, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(id, RequestIds.current());
    }

    /**
     * 修改角色名称、排序和备注。
     */
    @Operation(summary = "编辑角色")
    @RequirePermission("system:role:update")
    @AdminOperation(module = "角色", type = AdminOperationType.UPDATE, description = "编辑角色")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminRoleSaveDTO request) {
        roles.update(id, request, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 启用或停用角色。停用后该角色的权限不再生效。
     */
    @Operation(summary = "启用或停用角色")
    @RequirePermission("system:role:update")
    @AdminOperation(module = "角色", type = AdminOperationType.UPDATE, description = "修改角色状态")
    @PostMapping("/{id}/status")
    public ApiResponse<Void> status(@PathVariable long id, @Valid @RequestBody AdminStatusDTO request) {
        roles.changeStatus(id, request.getStatus(), AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 删除没有账号绑定的角色。
     */
    @Operation(summary = "删除角色")
    @RequirePermission("system:role:delete")
    @AdminOperation(module = "角色", type = AdminOperationType.DELETE, description = "删除角色")
    @PostMapping("/{id}/delete")
    public ApiResponse<Void> delete(@PathVariable long id) {
        roles.delete(id, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 按整组替换角色的菜单权限。
     */
    @Operation(summary = "分配权限")
    @RequirePermission("system:role:authorize")
    @AdminOperation(module = "角色", type = AdminOperationType.UPDATE, description = "分配权限")
    @PostMapping("/{id}/authorize")
    public ApiResponse<Void> authorize(@PathVariable long id, @RequestBody(required = false) AdminIdsDTO request) {
        roles.authorize(id, request == null || request.getIds() == null ? List.of() : request.getIds(), AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 角色已分配的菜单。
     */
    @Operation(summary = "角色权限")
    @RequirePermission("system:role:list")
    @GetMapping("/{id}/permissions")
    public ApiResponse<List<AdminMenuVO>> permissions(@PathVariable long id) {
        return ApiResponse.ok(roles.permissions(id), RequestIds.current());
    }

    /**
     * 绑定了该角色的账号。
     */
    @Operation(summary = "角色账号")
    @RequirePermission("system:role:list")
    @GetMapping("/{id}/users")
    public ApiResponse<List<AdminUserVO>> users(@PathVariable long id) {
        return ApiResponse.ok(roles.users(id), RequestIds.current());
    }
}
