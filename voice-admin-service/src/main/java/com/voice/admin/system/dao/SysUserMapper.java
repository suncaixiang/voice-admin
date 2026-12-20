package com.voice.admin.system.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.system.AdminStatus;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.admin.system.model.SysUserPageQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 后台账号。
 *
 * @author scx
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUserDO> {
    /** 在撤销旧会话的同一条更新中写入凭证，避免把登录时间和状态等旧值写回。 */
    @Update("""
            UPDATE sys_user SET password_hash=#{hash}, must_change_password=#{mustChange},
                updated_by=#{operatorId}, auth_version=auth_version+1
            WHERE id=#{id} AND deleted=0 AND auth_version=#{version}
            """)
    int changeCredential(@Param("id") long id, @Param("version") long version, @Param("hash") String hash,
                         @Param("mustChange") int mustChange, @Param("operatorId") long operatorId);

    /** 所有影响受保护账号数量的写操作先锁同一行，再读取业务快照。 */
    @Select("SELECT id FROM sys_rbac_guard WHERE id=1 FOR UPDATE")
    Integer lockPolicy();

    /** 改密、停用及删除不依赖 Redis 回调才能撤销凭证。 */
    @Update("UPDATE sys_user SET auth_version=auth_version+1 WHERE id=#{id}")
    int revoke(@Param("id") long id);

    /** 授权变更与版本失效同事务提交。 */
    @Update("""
            <script>
            UPDATE sys_user SET permission_version=permission_version+1, modified=modified
            WHERE deleted=0 AND id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    int invalidate(@Param("ids") List<Long> ids);

    /** 登录只记录登录信息，禁止把旧账号快照中的密码和启停状态写回。 */
    @Update("UPDATE sys_user SET last_login_at=#{lastLoginAt}, last_login_ip=#{lastLoginIp} "
            + "WHERE id=#{id} AND deleted=0 AND auth_version=#{authVersion} AND status='ENABLED'")
    int recordLogin(SysUserDO user);

    /**
     * 按登录账号查询未删除账号。
     *
     * @param username 登录账号
     * @return 账号，没有时为空
     */
    @Select("""
            SELECT * FROM sys_user
            WHERE username = #{username} AND deleted = 0
            LIMIT 1
            """)
    SysUserDO getByUsername(@Param("username") String username);

    /**
     * 按条件分页查询未删除账号。总数和翻页由 MyBatis-Plus 分页插件处理。
     *
     * @param page  页码和每页条数
     * @param query 筛选条件
     * @return 当前页，含总条数
     */
    @Select("""
            <script>
            SELECT * FROM sys_user u
            """ + SysUserSql.FILTER + """
            ORDER BY u.id DESC
            </script>
            """)
    Page<SysUserDO> page(Page<SysUserDO> page, @Param("query") SysUserPageQuery query);

    /**
     * 逻辑删除，并把 deleted 写成该行 id。
     *
     * @param id 账号主键
     * @param updatedBy 操作人
     * @return 更新行数
     */
    @Update("""
            UPDATE sys_user
            SET deleted = id, updated_by = #{updatedBy}
            WHERE id = #{id} AND deleted = 0
            """)
    int markDeleted(@Param("id") long id, @Param("updatedBy") long updatedBy);

    /**
     * 统计仍启用、且持有启用中受保护角色的账号。
     *
     * @return 账号数
     */
    @Select("SELECT COUNT(DISTINCT u.id) FROM sys_user u "
            + "JOIN sys_user_role ur ON ur.user_id = u.id "
            + "JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0 AND r.protected = 1 AND r.status = '" + AdminStatus.ENABLED_CODE + "' "
            + "WHERE u.deleted = 0 AND u.status = '" + AdminStatus.ENABLED_CODE + "'")
    int countEnabledProtected();

    /**
     * 该账号绑定的受保护角色数量。
     *
     * @param userId 账号主键
     * @return 角色数
     */
    @Select("""
            SELECT COUNT(*)
            FROM sys_user_role ur
            JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0 AND r.protected = 1
            WHERE ur.user_id = #{userId}
            """)
    int countProtectedRoles(@Param("userId") long userId);

    /**
     * 该账号绑定的、仍启用的受保护角色数量。
     *
     * @param userId 账号主键
     * @return 角色数
     */
    @Select("SELECT COUNT(*) FROM sys_user_role ur "
            + "JOIN sys_role r ON r.id = ur.role_id AND r.deleted = 0 AND r.protected = 1 AND r.status = '" + AdminStatus.ENABLED_CODE + "' "
            + "WHERE ur.user_id = #{userId}")
    int countEnabledProtectedRoles(@Param("userId") long userId);
}
