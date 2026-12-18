package com.voice.admin.system.service;

import com.voice.admin.module.system.model.request.AdminRolePageQuery;
import com.voice.admin.module.system.model.request.AdminRoleSaveDTO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.system.AdminOperator;
import com.voice.common.api.OffsetPage;

import java.util.List;

/**
 * 后台角色。
 *
 * @author scx
 */
public interface AdminRoleService {
    /**
     * 分页查询未删除的角色。
     *
     * @param query 名称、编码、状态和分页
     * @return 当前页
     */
    OffsetPage<AdminRoleVO> page(AdminRolePageQuery query);

    /**
     * 角色详情。
     *
     * @param id 角色主键
     * @return 角色
     */
    AdminRoleVO get(long id);

    /**
     * 角色已分配的菜单和按钮。
     *
     * @param id 角色主键
     * @return 菜单列表
     */
    List<AdminMenuVO> permissions(long id);

    /**
     * 绑定该角色的账号。
     *
     * @param id 角色主键
     * @return 账号列表
     */
    List<AdminUserVO> users(long id);

    /**
     * 新建角色。
     *
     * @param request 角色内容
     * @param operator 操作人
     * @return 新角色主键
     */
    long create(AdminRoleSaveDTO request, AdminOperator operator);

    /**
     * 修改角色名称、排序和备注。
     *
     * @param id 角色主键
     * @param request 角色内容
     * @param operator 操作人
     */
    void update(long id, AdminRoleSaveDTO request, AdminOperator operator);

    /**
     * 启用或停用角色。
     *
     * @param id 角色主键
     * @param status ENABLED 或 DISABLED
     * @param operator 操作人
     */
    void changeStatus(long id, String status, AdminOperator operator);

    /**
     * 逻辑删除角色。已分配给账号时不允许删除。
     *
     * @param id 角色主键
     * @param operator 操作人
     */
    void delete(long id, AdminOperator operator);

    /**
     * 按整组替换角色的菜单权限。
     *
     * @param id 角色主键
     * @param menuIds 菜单主键
     * @param operator 操作人，只能分配自己已有的权限
     */
    void authorize(long id, List<Long> menuIds, AdminOperator operator);
}
