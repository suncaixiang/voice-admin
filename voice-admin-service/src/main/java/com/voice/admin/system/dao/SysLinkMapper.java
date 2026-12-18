package com.voice.admin.system.dao;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 账号角色、角色菜单的关联。授权时整组替换。
 *
 * @author scx
 */
@Mapper
public interface SysLinkMapper {
    /**
     * 清空账号的角色。
     *
     * @param userId 账号主键
     * @return 删除行数
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteUserRoles(@Param("userId") long userId);

    /** 批量写入已校验且去重的绑定，调用方跳过空集合。 */
    @Insert("""
            <script>
            INSERT INTO sys_user_role (user_id, role_id) VALUES
            <foreach collection="ids" item="id" separator=",">(#{userId}, #{id})</foreach>
            </script>
            """)
    int insertUserRoles(@Param("userId") long userId, @Param("ids") List<Long> ids);

    /**
     * 账号已绑定的角色主键。
     *
     * @param userId 账号主键
     * @return 角色主键
     */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> listRoleIds(@Param("userId") long userId);

    /**
     * 绑定该角色的账号数量。
     *
     * @param roleId 角色主键
     * @return 账号数
     */
    @Select("SELECT COUNT(*) FROM sys_user_role WHERE role_id = #{roleId}")
    int countUsersByRole(@Param("roleId") long roleId);

    /**
     * 绑定该角色、且未删除的账号主键。
     *
     * @param roleId 角色主键
     * @return 账号主键
     */
    @Select("""
            SELECT u.id
            FROM sys_user u
            JOIN sys_user_role ur ON ur.user_id = u.id
            WHERE ur.role_id = #{roleId} AND u.deleted = 0
            ORDER BY u.id DESC
            """)
    List<Long> listUserIdsByRole(@Param("roleId") long roleId);

    /**
     * 清空角色的菜单。
     *
     * @param roleId 角色主键
     * @return 删除行数
     */
    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    int deleteRoleMenus(@Param("roleId") long roleId);

    /** 批量写入已校验且去重的绑定，调用方跳过空集合。 */
    @Insert("""
            <script>
            INSERT INTO sys_role_menu (role_id, menu_id) VALUES
            <foreach collection="ids" item="id" separator=",">(#{roleId}, #{id})</foreach>
            </script>
            """)
    int insertRoleMenus(@Param("roleId") long roleId, @Param("ids") List<Long> ids);

    /**
     * 角色已分配的菜单主键。
     *
     * @param roleId 角色主键
     * @return 菜单主键
     */
    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Long> listMenuIds(@Param("roleId") long roleId);

    /**
     * 引用该菜单的角色数量。
     *
     * @param menuId 菜单主键
     * @return 角色数
     */
    @Select("SELECT COUNT(*) FROM sys_role_menu WHERE menu_id = #{menuId}")
    int countRolesByMenu(@Param("menuId") long menuId);

    /**
     * 通过角色持有该菜单的账号主键。
     *
     * @param menuId 菜单主键
     * @return 账号主键
     */
    @Select("""
            SELECT DISTINCT ur.user_id
            FROM sys_user_role ur
            JOIN sys_role_menu rm ON rm.role_id = ur.role_id
            WHERE rm.menu_id = #{menuId}
            """)
    List<Long> listUserIdsByMenu(@Param("menuId") long menuId);
}
