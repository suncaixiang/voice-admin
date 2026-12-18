-- MySQL 8，只读。先选择后台库 voice_admin。升级前后各运行一次。
-- 互斥表可能尚未创建，此脚本只读元数据。确认表存在后再按升级说明核对 id=1 的实际记录。
SELECT DATABASE() AS selected_database, @@session.time_zone AS session_time_zone;

WITH expected (target_table, target_column) AS (
    SELECT 'sys_user', 'auth_version'
    UNION ALL SELECT 'sys_user', 'permission_version'
    UNION ALL SELECT 'sys_rbac_guard', 'id'
    UNION ALL SELECT 'sys_rbac_guard', 'created'
    UNION ALL SELECT 'sys_rbac_guard', 'modified'
)
SELECT e.target_table, e.target_column,
       CASE WHEN COALESCE(DATABASE(), '') <> 'voice_admin' THEN '请先选择后台库'
            WHEN t.table_name IS NULL THEN '表缺失或不可见'
            WHEN c.column_name IS NULL THEN '缺列'
            ELSE '列存在，核对定义' END AS check_result,
       t.engine, c.column_type, c.is_nullable, c.column_default, c.extra, c.column_key
FROM expected e
LEFT JOIN information_schema.tables t ON t.table_schema = DATABASE() AND t.table_name = e.target_table
LEFT JOIN information_schema.columns c ON c.table_schema = DATABASE()
    AND c.table_name = e.target_table AND c.column_name = e.target_column
ORDER BY e.target_table, e.target_column;
