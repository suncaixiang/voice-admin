package com.voice.admin.system.dao;

/**
 * 操作日志列表和总数共用的筛选条件。
 *
 * @author scx
 */
final class SysOperationLogSql {
    static final String FILTER = """
            WHERE 1 = 1
            <if test="query.username != null and query.username != ''">
              AND operator_username LIKE CONCAT('%', #{query.username}, '%')
            </if>
            <if test="query.module != null and query.module != ''">
              AND module = #{query.module}
            </if>
            <if test="query.result != null and query.result != ''">
              AND result = #{query.result}
            </if>
            <if test="query.from != null">
              AND operated_at &gt;= #{query.from}
            </if>
            <if test="query.to != null">
              AND operated_at &lt; #{query.to}
            </if>
            """;

    private SysOperationLogSql() {
    }
}