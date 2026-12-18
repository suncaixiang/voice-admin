package com.voice.admin.system.dao;

/**
 * 账号列表和总数共用的筛选条件。
 *
 * @author scx
 */
final class SysUserSql {
    static final String FILTER = """
            WHERE u.deleted = 0
            <if test="query.username != null and query.username != ''">
              AND u.username LIKE CONCAT('%', #{query.username}, '%')
            </if>
            <if test="query.displayName != null and query.displayName != ''">
              AND u.display_name LIKE CONCAT('%', #{query.displayName}, '%')
            </if>
            <if test="query.status != null and query.status != ''">
              AND u.status = #{query.status}
            </if>
            <if test="query.roleId != null">
              AND EXISTS (
                SELECT 1 FROM sys_user_role ur
                WHERE ur.user_id = u.id AND ur.role_id = #{query.roleId}
              )
            </if>
            <if test="query.createdFrom != null">
              AND u.created &gt;= #{query.createdFrom}
            </if>
            <if test="query.createdTo != null">
              AND u.created &lt; #{query.createdTo}
            </if>
            """;

    private SysUserSql() {
    }
}
