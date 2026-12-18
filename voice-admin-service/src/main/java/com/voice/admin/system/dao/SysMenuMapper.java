package com.voice.admin.system.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.voice.admin.system.AdminMenuType;
import com.voice.admin.system.AdminStatus;
import com.voice.admin.system.dataobject.SysMenuDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 菜单和按钮权限。
 *
 * @author scx
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenuDO> {
    /** 授权校验保留停用菜单并排除软删除行。 */
    @Select("""
            <script>
            SELECT * FROM sys_menu WHERE deleted=0 AND id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    List<SysMenuDO> activeRows(@Param("ids") List<Long> ids);

    /** 账号分配角色时一次查询全部启用菜单权限。 */
    @Select("""
            <script>
            SELECT DISTINCT m.permission_code FROM sys_menu m JOIN sys_role_menu rm ON rm.menu_id=m.id
            WHERE m.deleted=0 AND m.status='ENABLED' AND TRIM(m.permission_code) != '' AND rm.role_id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    List<String> enabledCodes(@Param("ids") List<Long> ids);

    /**
     * 全部未删除菜单，按排序返回。
     *
     * @return 菜单列表
     */
    @Select("""
            SELECT * FROM sys_menu
            WHERE deleted = 0
            ORDER BY sort ASC, id ASC
            """)
    List<SysMenuDO> listActive();

    /**
     * 账号通过启用角色持有的权限标识。
     *
     * @param userId 账号主键
     * @return 权限标识
     */
    @Select("SELECT DISTINCT m.permission_code FROM sys_user_role ur "
            + "JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0 AND r.status = '" + AdminStatus.ENABLED_CODE + "' "
            + "JOIN sys_role_menu rm ON rm.role_id = r.id "
            + "JOIN sys_menu m ON m.id = rm.menu_id AND m.deleted = 0 AND m.status = '" + AdminStatus.ENABLED_CODE + "' "
            + "WHERE ur.user_id = #{userId} AND m.permission_code IS NOT NULL AND m.permission_code <> ''")
    List<String> listPermissionCodes(@Param("userId") long userId);

    /**
     * 账号可见的目录和页面，不含按钮。
     *
     * @param userId 账号主键
     * @return 菜单列表
     */
    @Select("SELECT DISTINCT m.* FROM sys_user_role ur "
            + "JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0 AND r.status = '" + AdminStatus.ENABLED_CODE + "' "
            + "JOIN sys_role_menu rm ON rm.role_id = r.id "
            + "JOIN sys_menu m ON m.id = rm.menu_id AND m.deleted = 0 AND m.status = '" + AdminStatus.ENABLED_CODE + "' AND m.visible = 1 "
            + "WHERE ur.user_id = #{userId} AND m.menu_type IN ('" + AdminMenuType.DIRECTORY_CODE + "', '" + AdminMenuType.MENU_CODE + "') "
            + "ORDER BY m.sort ASC, m.id ASC")
    List<SysMenuDO> listVisibleMenus(@Param("userId") long userId);

    /**
     * 角色已分配、且未删除的菜单。
     *
     * @param roleId 角色主键
     * @return 菜单列表
     */
    @Select("""
            SELECT m.*
            FROM sys_menu m
            JOIN sys_role_menu rm ON rm.menu_id = m.id
            WHERE rm.role_id = #{roleId} AND m.deleted = 0
            ORDER BY m.sort ASC, m.id ASC
            """)
    List<SysMenuDO> listByRole(@Param("roleId") long roleId);

    /**
     * 未删除的直接子菜单数量。
     *
     * @param parentId 父级菜单
     * @return 子菜单数
     */
    @Select("SELECT COUNT(*) FROM sys_menu WHERE parent_id = #{parentId} AND deleted = 0")
    int countChildren(@Param("parentId") long parentId);

    /**
     * 除指定菜单外，使用该权限标识的未删除菜单数量。
     *
     * @param permissionCode 权限标识
     * @param excludeId 排除的菜单主键，新建时传 0
     * @return 数量
     */
    @Select("""
            SELECT COUNT(*) FROM sys_menu
            WHERE permission_code = #{permissionCode} AND deleted = 0
              AND id <> #{excludeId}
            """)
    int countPermission(@Param("permissionCode") String permissionCode, @Param("excludeId") long excludeId);

    /**
     * 逻辑删除，并把 deleted 写成该行 id。
     *
     * @param id 菜单主键
     * @param updatedBy 操作人
     * @return 更新行数
     */
    @Update("""
            UPDATE sys_menu
            SET deleted = id, updated_by = #{updatedBy}
            WHERE id = #{id} AND deleted = 0
            """)
    int markDeleted(@Param("id") long id, @Param("updatedBy") long updatedBy);
}
