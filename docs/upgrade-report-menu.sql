-- 已有运营后台在 voice_admin 库执行。需已升级权限版本和 sys_rbac_guard。
-- 默认只授予超级管理员，其他运营角色按需在角色管理中分配「用户管理 / 举报管理」。
START TRANSACTION;
SELECT id FROM sys_rbac_guard WHERE id = 1 FOR UPDATE;

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, icon, sort, visible, status)
SELECT 0, '用户管理', 'DIRECTORY', 'User', '/user', 'user', 3, 1, 'ENABLED'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE menu_type = 'DIRECTORY' AND route_path = '/user' AND deleted = 0
);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '举报管理', 'MENU', 'UserReport', '/user/report', 'user/report/index', 'user:report:list', 3, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/user' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'user:report:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, '处理举报', 'BUTTON', 'user:report:handle', 1, 1, 'ENABLED'
FROM sys_menu m
WHERE m.permission_code = 'user:report:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'user:report:handle');

-- 仅在即将补授权时刷新对应账号的权限快照，重复执行不再增加版本。
UPDATE sys_user u
JOIN sys_user_role ur ON ur.user_id = u.id
JOIN sys_role r ON r.id = ur.role_id
JOIN sys_menu m ON m.deleted = 0 AND (
  (m.menu_type = 'DIRECTORY' AND m.route_path = '/user') OR m.permission_code IN ('user:report:list', 'user:report:handle')
)
LEFT JOIN sys_role_menu rm ON rm.role_id = r.id AND rm.menu_id = m.id
SET u.permission_version = u.permission_version + 1
WHERE u.deleted = 0 AND r.role_code = 'SUPER_ADMIN' AND r.deleted = 0 AND rm.menu_id IS NULL;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id
FROM sys_role r
JOIN sys_menu m ON m.deleted = 0 AND (
  (m.menu_type = 'DIRECTORY' AND m.route_path = '/user') OR m.permission_code IN ('user:report:list', 'user:report:handle')
)
LEFT JOIN sys_role_menu rm ON rm.role_id = r.id AND rm.menu_id = m.id
WHERE r.role_code = 'SUPER_ADMIN' AND r.deleted = 0 AND rm.menu_id IS NULL;

COMMIT;
