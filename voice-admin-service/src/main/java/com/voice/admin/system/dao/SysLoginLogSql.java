package com.voice.admin.system.dao;

/**
 * 登录日志列表和总数共用的筛选条件。
 *
 * @author scx
 */
final class SysLoginLogSql {
    static final String FILTER = """
            WHERE 1 = 1
            <if test="query.username != null and query.username != ''">
              AND username LIKE CONCAT('%', #{query.username}, '%')
            </if>
            <if test="query.loginIp != null and query.loginIp != ''">
              AND login_ip = #{query.loginIp}
            </if>
            <if test="query.status != null and query.status != ''">
              AND status = #{query.status}
            </if>
            <if test="query.from != null">
              AND login_at &gt;= #{query.from}
            </if>
            <if test="query.to != null">
              AND login_at &lt; #{query.to}
            </if>
            """;

    private SysLoginLogSql() {
    }
}
