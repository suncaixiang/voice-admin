-- 已有运营后台在 voice_admin 库执行。需已升级权限版本和 sys_rbac_guard。
-- 默认只授予超级管理员，其他运营角色按需在角色管理中分配「房间管理 / 解散申请」。
START TRANSACTION;
SELECT id FROM sys_rbac_guard WHERE id = 1 FOR UPDATE;

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, icon, sort, visible, status)
SELECT 0, '房间管理', 'DIRECTORY', 'Room', '/room', 'home', 4, 1, 'ENABLED'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE menu_type = 'DIRECTORY' AND route_path = '/room' AND deleted = 0
);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '解散申请', 'MENU', 'RoomDissolve', '/room/dissolve', 'room/dissolve/index', 'room:dissolve:list', 3, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/room' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'room:dissolve:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, '审核解散申请', 'BUTTON', 'room:dissolve:review', 1, 1, 'ENABLED'
FROM sys_menu m
WHERE m.permission_code = 'room:dissolve:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'room:dissolve:review');

-- 仅在即将补授权时刷新对应账号的权限快照，重复执行不再增加版本。
UPDATE sys_user u
JOIN sys_user_role ur ON ur.user_id = u.id
JOIN sys_role r ON r.id = ur.role_id
JOIN sys_menu m ON m.deleted = 0 AND (
  (m.menu_type = 'DIRECTORY' AND m.route_path = '/room') OR m.permission_code IN ('room:dissolve:list', 'room:dissolve:review')
)
LEFT JOIN sys_role_menu rm ON rm.role_id = r.id AND rm.menu_id = m.id
SET u.permission_version = u.permission_version + 1
WHERE u.deleted = 0 AND r.role_code = 'SUPER_ADMIN' AND r.deleted = 0 AND rm.menu_id IS NULL;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id
FROM sys_role r
JOIN sys_menu m ON m.deleted = 0 AND (
  (m.menu_type = 'DIRECTORY' AND m.route_path = '/room') OR m.permission_code IN ('room:dissolve:list', 'room:dissolve:review')
)
LEFT JOIN sys_role_menu rm ON rm.role_id = r.id AND rm.menu_id = m.id
WHERE r.role_code = 'SUPER_ADMIN' AND r.deleted = 0 AND rm.menu_id IS NULL;

COMMIT;
