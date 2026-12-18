package com.voice.admin.system.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.system.dataobject.SysRoleDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 后台角色。
 *
 * @author scx
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRoleDO> {
    /**
     * 按角色编码查询未删除角色。
     *
     * @param roleCode 角色编码
     * @return 角色，没有时为空
     */
    @Select("""
            SELECT * FROM sys_role
            WHERE role_code = #{roleCode} AND deleted = 0
            LIMIT 1
            """)
    SysRoleDO getByCode(@Param("roleCode") String roleCode);

    /**
     * 按名称、编码和状态分页查询未删除角色。总数和翻页由 MyBatis-Plus 分页插件处理。
     *
     * @param page     页码和每页条数
     * @param roleName 角色名称
     * @param roleCode 角色编码
     * @param status   状态
     * @return 当前页，含总条数
     */
    @Select("""
            <script>
            SELECT * FROM sys_role
            WHERE deleted = 0
            <if test="roleName != null and roleName != ''">
              AND role_name LIKE CONCAT('%', #{roleName}, '%')
            </if>
            <if test="roleCode != null and roleCode != ''">
              AND role_code LIKE CONCAT('%', #{roleCode}, '%')
            </if>
            <if test="status != null and status != ''">
              AND status = #{status}
            </if>
            ORDER BY sort ASC, id DESC
            </script>
            """)
    Page<SysRoleDO> page(Page<SysRoleDO> page,
                         @Param("roleName") String roleName,
                         @Param("roleCode") String roleCode,
                         @Param("status") String status);

    /**
     * 逻辑删除，并把 deleted 写成该行 id。
     *
     * @param id 角色主键
     * @param updatedBy 操作人
     * @return 更新行数
     */
    @Update("""
            UPDATE sys_role
            SET deleted = id, updated_by = #{updatedBy}
            WHERE id = #{id} AND deleted = 0
            """)
    int markDeleted(@Param("id") long id, @Param("updatedBy") long updatedBy);

    /**
     * 按主键查询未删除角色。
     *
     * @param ids 角色主键
     * @return 角色列表
     */
    @Select("""
            <script>
            SELECT * FROM sys_role
            WHERE deleted = 0 AND id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    List<SysRoleDO> listByIds(@Param("ids") List<Long> ids);

    /** 一次加载当前页账号的角色，保持单账号查询的排序。 */
    @Select("""
            <script>
            SELECT r.*, ur.user_id AS bound_user_id
            FROM sys_role r JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE r.deleted = 0 AND ur.user_id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            ORDER BY ur.user_id, r.sort ASC, r.id ASC
            </script>
            """)
    List<SysRoleDO> listByUsers(@Param("ids") List<Long> ids);

    /**
     * 账号绑定的未删除角色。
     *
     * @param userId 账号主键
     * @return 角色列表
     */
    @Select("""
            SELECT r.*
            FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND r.deleted = 0
            ORDER BY r.sort ASC, r.id ASC
            """)
    List<SysRoleDO> listByUser(@Param("userId") long userId);
}
