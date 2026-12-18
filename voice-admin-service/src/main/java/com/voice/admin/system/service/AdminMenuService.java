package com.voice.admin.system.service;

import com.voice.admin.module.system.model.request.AdminMenuSaveDTO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.system.AdminOperator;

import java.util.List;
import java.util.Set;

/**
 * 菜单和操作权限。
 *
 * @author scx
 */
public interface AdminMenuService {
    /**
     * 全部未删除菜单，按排序返回。
     *
     * @return 菜单树
     */
    List<AdminMenuVO> tree();

    /**
     * 菜单详情。
     *
     * @param id 菜单主键
     * @return 菜单
     */
    AdminMenuVO get(long id);

    /**
     * 新建菜单或按钮。
     *
     * @param request 菜单内容
     * @param operator 操作人
     * @return 新菜单主键
     */
    long create(AdminMenuSaveDTO request, AdminOperator operator);

    /**
     * 修改菜单。
     *
     * @param id 菜单主键
     * @param request 菜单内容
     * @param operator 操作人
     */
    void update(long id, AdminMenuSaveDTO request, AdminOperator operator);

    /**
     * 删除没有子级、也没有角色引用的菜单。
     *
     * @param id 菜单主键
     * @param operator 操作人
     */
    void delete(long id, AdminOperator operator);

    /**
     * 启用或停用。停用后权限不再计入账号。
     *
     * @param id 菜单主键
     * @param status ENABLED 或 DISABLED
     * @param operator 操作人
     */
    void changeStatus(long id, String status, AdminOperator operator);

    /**
     * 当前账号可见的目录和页面，不含按钮。
     *
     * @param userId 账号主键
     * @return 菜单树
     */
    List<AdminMenuVO> visibleOf(long userId);

    /**
     * 当前账号持有的权限标识，含按钮。
     *
     * @param userId 账号主键
     * @param version 当前账号的数据库权限版本
     * @return 权限标识
     */
    Set<String> permissionsOf(long userId, long version);
}
