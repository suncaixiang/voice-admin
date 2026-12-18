package com.voice.admin.web.system;

import com.voice.admin.module.system.model.request.AdminMenuSaveDTO;
import com.voice.admin.module.system.model.request.AdminStatusDTO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.RequirePermission;
import com.voice.admin.system.service.AdminMenuService;
import com.voice.common.api.ApiResponse;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单和按钮权限。
 *
 * @author scx
 */
@Tag(name = "后台菜单")
@RestController
@RequestMapping("/system/menus")
public class AdminMenuController {
    /** 菜单和操作权限。 */
    @Resource
    private AdminMenuService menus;

    /**
     * 全部未删除菜单，按树返回。
     */
    @Operation(summary = "菜单树")
    @RequirePermission("system:menu:list")
    @GetMapping("/tree")
    public ApiResponse<List<AdminMenuVO>> tree() {
        return ApiResponse.ok(menus.tree(), RequestIds.current());
    }

    /**
     * 菜单详情。
     */
    @Operation(summary = "菜单详情")
    @RequirePermission("system:menu:list")
    @GetMapping("/{id}/detail")
    public ApiResponse<AdminMenuVO> get(@PathVariable long id) {
        return ApiResponse.ok(menus.get(id), RequestIds.current());
    }

    /**
     * 新建菜单或按钮。
     */
    @Operation(summary = "新建菜单")
    @RequirePermission("system:menu:create")
    @AdminOperation(module = "菜单", type = AdminOperationType.CREATE, description = "新建菜单")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminMenuSaveDTO request) {
        long id = menus.create(request, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(id, RequestIds.current());
    }

    /**
     * 修改菜单。
     */
    @Operation(summary = "编辑菜单")
    @RequirePermission("system:menu:update")
    @AdminOperation(module = "菜单", type = AdminOperationType.UPDATE, description = "编辑菜单")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminMenuSaveDTO request) {
        menus.update(id, request, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 删除没有子级、也没有角色引用的菜单。
     */
    @Operation(summary = "删除菜单")
    @RequirePermission("system:menu:delete")
    @AdminOperation(module = "菜单", type = AdminOperationType.DELETE, description = "删除菜单")
    @PostMapping("/{id}/delete")
    public ApiResponse<Void> delete(@PathVariable long id) {
        menus.delete(id, AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 启用或停用。停用后权限不再计入账号。
     */
    @Operation(summary = "启用或停用菜单")
    @RequirePermission("system:menu:update")
    @AdminOperation(module = "菜单", type = AdminOperationType.UPDATE, description = "修改菜单状态")
    @PostMapping("/{id}/status")
    public ApiResponse<Void> status(@PathVariable long id, @Valid @RequestBody AdminStatusDTO request) {
        menus.changeStatus(id, request.getStatus(), AdminOperator.of(AdminContext.require()));
        return ApiResponse.ok(null, RequestIds.current());
    }
}
