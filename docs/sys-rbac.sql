CREATE DATABASE IF NOT EXISTS voice_admin
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;
USE voice_admin;

CREATE TABLE IF NOT EXISTS sys_user (
  id                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username              VARCHAR(64)  NOT NULL COMMENT '登录账号',
  auth_version BIGINT NOT NULL DEFAULT 0 COMMENT '登录失效版本',
  permission_version BIGINT NOT NULL DEFAULT 0 COMMENT '权限快照版本',
  password_hash         VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希，不存明文',
  display_name          VARCHAR(64)  NOT NULL COMMENT '姓名',
  status                VARCHAR(16)  NOT NULL COMMENT 'ENABLED启用 DISABLED停用',
  remark                VARCHAR(255) NULL     COMMENT '备注',
  last_login_at         DATETIME(3)  NULL     COMMENT '最近登录时间',
  last_login_ip         VARCHAR(45)  NULL     COMMENT '最近登录IP',
  must_change_password  TINYINT      NOT NULL DEFAULT 0 COMMENT '1表示重置后必须修改密码',
  created_by            BIGINT       NULL     COMMENT '创建人 sys_user.id',
  updated_by            BIGINT       NULL     COMMENT '更新人 sys_user.id',
  created               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  deleted               BIGINT       NOT NULL DEFAULT 0 COMMENT '0未删除，删除后写成该行id',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username_deleted (username, deleted),
  KEY idx_display_name (display_name),
  KEY idx_status_created (status, created)
) COMMENT '后台账号';

CREATE TABLE IF NOT EXISTS sys_rbac_guard (
  id TINYINT NOT NULL COMMENT '权限变更串行锁，固定为1',
  created DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT '后台权限写入互斥';
INSERT IGNORE INTO sys_rbac_guard (id) VALUES (1);

CREATE TABLE IF NOT EXISTS sys_role (
  id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  role_name    VARCHAR(64)  NOT NULL COMMENT '角色名称',
  role_code    VARCHAR(64)  NOT NULL COMMENT '角色编码，如 SUPER_ADMIN',
  status       VARCHAR(16)  NOT NULL COMMENT 'ENABLED启用 DISABLED停用',
  sort         INT          NOT NULL DEFAULT 0 COMMENT '排序，小的在前',
  remark       VARCHAR(255) NULL     COMMENT '备注',
  protected    TINYINT      NOT NULL DEFAULT 0 COMMENT '1表示受保护的超级管理员角色',
  created_by   BIGINT       NULL     COMMENT '创建人 sys_user.id',
  updated_by   BIGINT       NULL     COMMENT '更新人 sys_user.id',
  created      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  deleted      BIGINT       NOT NULL DEFAULT 0 COMMENT '0未删除，删除后写成该行id',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_code_deleted (role_code, deleted),
  KEY idx_status_sort (status, sort)
) COMMENT '后台角色';

CREATE TABLE IF NOT EXISTS sys_menu (
  id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  parent_id        BIGINT       NOT NULL DEFAULT 0 COMMENT '父级菜单，0为根',
  menu_name        VARCHAR(64)  NOT NULL COMMENT '菜单名称',
  menu_type        VARCHAR(16)  NOT NULL COMMENT 'DIRECTORY目录 MENU页面 BUTTON操作',
  route_name       VARCHAR(64)  NULL     COMMENT '路由名称',
  route_path       VARCHAR(128) NULL     COMMENT '路由地址',
  component        VARCHAR(128) NULL     COMMENT '前端组件路径',
  icon             VARCHAR(64)  NULL     COMMENT '菜单图标',
  permission_code  VARCHAR(64)  NULL     COMMENT '权限标识，目录可空，按钮必填',
  sort             INT          NOT NULL DEFAULT 0 COMMENT '排序，小的在前',
  visible          TINYINT      NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏，隐藏仍可能有权限',
  status           VARCHAR(16)  NOT NULL COMMENT 'ENABLED启用 DISABLED停用',
  remark           VARCHAR(255) NULL     COMMENT '备注',
  created_by       BIGINT       NULL     COMMENT '创建人 sys_user.id',
  updated_by       BIGINT       NULL     COMMENT '更新人 sys_user.id',
  created          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  deleted          BIGINT       NOT NULL DEFAULT 0 COMMENT '0未删除，删除后写成该行id',
  PRIMARY KEY (id),
  UNIQUE KEY uk_permission_code (permission_code),
  KEY idx_parent_sort (parent_id, sort)
) COMMENT '菜单和操作权限';

CREATE TABLE IF NOT EXISTS sys_user_role (
  id        BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id   BIGINT   NOT NULL COMMENT 'sys_user.id',
  role_id   BIGINT   NOT NULL COMMENT 'sys_role.id',
  created   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_role (user_id, role_id),
  KEY idx_role_id (role_id)
) COMMENT '后台账号和角色';

CREATE TABLE IF NOT EXISTS sys_role_menu (
  id        BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  role_id   BIGINT   NOT NULL COMMENT 'sys_role.id',
  menu_id   BIGINT   NOT NULL COMMENT 'sys_menu.id',
  created   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_menu (role_id, menu_id),
  KEY idx_menu_id (menu_id)
) COMMENT '角色和菜单权限';

CREATE TABLE IF NOT EXISTS sys_login_log (
  id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id         BIGINT       NULL     COMMENT '登录成功时的 sys_user.id，失败可空',
  username        VARCHAR(64)  NOT NULL COMMENT '当时填写的登录账号',
  login_ip        VARCHAR(45)  NOT NULL COMMENT '登录IP',
  browser         VARCHAR(128) NULL     COMMENT '浏览器',
  os_name         VARCHAR(128) NULL     COMMENT '操作系统',
  status          VARCHAR(16)  NOT NULL COMMENT 'SUCCESS成功 FAILURE失败',
  failure_reason  VARCHAR(255) NULL     COMMENT '失败原因，不记录密码和Token',
  login_at        DATETIME(3)  NOT NULL COMMENT '登录时间',
  created         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  PRIMARY KEY (id),
  KEY idx_username_login_at (username, login_at),
  KEY idx_ip_login_at (login_ip, login_at),
  KEY idx_status_login_at (status, login_at)
) COMMENT '后台登录日志';

CREATE TABLE IF NOT EXISTS sys_operation_log (
  id                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  operator_id        BIGINT       NULL     COMMENT '操作人 sys_user.id',
  operator_username  VARCHAR(64)  NOT NULL COMMENT '操作账号',
  module             VARCHAR(64)  NOT NULL COMMENT '操作模块',
  operation_type     VARCHAR(32)  NOT NULL COMMENT 'CREATE UPDATE DELETE ENABLE DISABLE ASSIGN RESET',
  description        VARCHAR(255) NOT NULL COMMENT '操作描述',
  target_id          VARCHAR(64)  NULL     COMMENT '操作对象ID',
  http_method        VARCHAR(16)  NOT NULL COMMENT '请求方法',
  request_uri        VARCHAR(255) NOT NULL COMMENT '请求地址',
  request_id         VARCHAR(64)  NULL     COMMENT '请求ID',
  before_data        TEXT         NULL     COMMENT '修改前数据，敏感字段已脱敏',
  after_data         TEXT         NULL     COMMENT '修改后数据，敏感字段已脱敏',
  client_ip          VARCHAR(45)  NULL     COMMENT '操作IP',
  result             VARCHAR(16)  NOT NULL COMMENT 'SUCCESS成功 FAILURE失败',
  failure_reason     VARCHAR(255) NULL     COMMENT '失败原因',
  elapsed_millis     INT          NOT NULL COMMENT '执行耗时，毫秒',
  operated_at        DATETIME(3)  NOT NULL COMMENT '操作时间',
  created            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，UTC+3',
  modified           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间，UTC+3',
  PRIMARY KEY (id),
  KEY idx_operator_time (operator_username, operated_at),
  KEY idx_module_time (module, operated_at),
  KEY idx_target (target_id)
) COMMENT '后台操作日志';

INSERT INTO sys_role (role_name, role_code, status, sort, remark, protected)
SELECT '超级管理员', 'SUPER_ADMIN', 'ENABLED', 1, '系统初始化', 1
WHERE NOT EXISTS (
  SELECT 1 FROM sys_role WHERE role_code = 'SUPER_ADMIN' AND deleted = 0
);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, icon, sort, visible, status)
SELECT 0, '系统设置', 'DIRECTORY', 'System', '/system', 'setting', 1, 1, 'ENABLED'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE menu_type = 'DIRECTORY' AND route_path = '/system' AND deleted = 0
);

UPDATE sys_menu
SET menu_name = '系统设置'
WHERE menu_type = 'DIRECTORY' AND route_path = '/system' AND deleted = 0 AND menu_name = '系统管理';

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '后台账号', 'MENU', 'SystemUser', '/system/users', 'system/user/index', 'system:user:list', 1, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/system' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'system:user:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增账号' menu_name, 'system:user:create' permission_code, 1 sort
  UNION ALL SELECT '编辑账号', 'system:user:update', 2
  UNION ALL SELECT '删除账号', 'system:user:delete', 3
  UNION ALL SELECT '分配角色', 'system:user:assign-role', 4
  UNION ALL SELECT '重置密码', 'system:user:reset-password', 5
  UNION ALL SELECT '启用停用', 'system:user:change-status', 6
) x
WHERE m.permission_code = 'system:user:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '角色管理', 'MENU', 'SystemRole', '/system/roles', 'system/role/index', 'system:role:list', 2, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/system' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'system:role:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增角色' menu_name, 'system:role:create' permission_code, 1 sort
  UNION ALL SELECT '编辑角色', 'system:role:update', 2
  UNION ALL SELECT '删除角色', 'system:role:delete', 3
  UNION ALL SELECT '角色授权', 'system:role:authorize', 4
) x
WHERE m.permission_code = 'system:role:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '菜单权限', 'MENU', 'SystemMenu', '/system/menus', 'system/menu/index', 'system:menu:list', 3, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/system' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'system:menu:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增菜单' menu_name, 'system:menu:create' permission_code, 1 sort
  UNION ALL SELECT '编辑菜单', 'system:menu:update', 2
  UNION ALL SELECT '删除菜单', 'system:menu:delete', 3
) x
WHERE m.permission_code = 'system:menu:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '登录日志', 'MENU', 'SystemLoginLog', '/system/logs/login', 'system/log/login', 'system:login-log:list', 4, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/system' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'system:login-log:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '操作日志', 'MENU', 'SystemOperationLog', '/system/logs/operation', 'system/log/operation', 'system:operation-log:list', 5, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/system' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'system:operation-log:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, icon, sort, visible, status)
SELECT 0, '基础配置管理', 'DIRECTORY', 'Config', '/config', 'control', 2, 1, 'ENABLED'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE menu_type = 'DIRECTORY' AND route_path = '/config' AND deleted = 0
);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '屏蔽词管理', 'MENU', 'ConfigSensitiveWord', '/config/sensitive-words', 'config/sensitive-word/index', 'config:sensitive-word:list', 1, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/config' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'config:sensitive-word:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增屏蔽词' menu_name, 'config:sensitive-word:create' permission_code, 1 sort
  UNION ALL SELECT '编辑屏蔽词', 'config:sensitive-word:update', 2
  UNION ALL SELECT '删除屏蔽词', 'config:sensitive-word:delete', 3
) x
WHERE m.permission_code = 'config:sensitive-word:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '用户设置', 'MENU', 'ConfigUserSetting', '/config/user-settings', 'config/user-setting/index', 'config:user-setting:detail', 2, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/config' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'config:user-setting:detail');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, '修改用户设置', 'BUTTON', 'config:user-setting:update', 1, 1, 'ENABLED'
FROM sys_menu m
WHERE m.permission_code = 'config:user-setting:detail' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = 'config:user-setting:update');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '国家配置', 'MENU', 'ConfigCountry', '/config/countries', 'config/country/index', 'config:country:list', 3, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/config' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'config:country:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增国家' menu_name, 'config:country:create' permission_code, 1 sort
  UNION ALL SELECT '编辑国家', 'config:country:update', 2
) x
WHERE m.permission_code = 'config:country:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '图片审核', 'MENU', 'ConfigMediaReview', '/config/media-reviews', 'config/media-review/index', 'config:media-review:list', 4, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/config' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'config:media-review:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '审核' menu_name, 'config:media-review:decide' permission_code, 1 sort
) x
WHERE m.permission_code = 'config:media-review:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, 'Banner 管理', 'MENU', 'ConfigBanner', '/config/banners', 'config/banner/index', 'config:banner:list', 5, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/config' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'config:banner:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增 Banner' menu_name, 'config:banner:create' permission_code, 1 sort
  UNION ALL SELECT '编辑 Banner', 'config:banner:update', 2
) x
WHERE m.permission_code = 'config:banner:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '房间设置', 'MENU', 'ConfigRoomSetting', '/config/room-settings', 'config/room-setting/index', 'config:room-setting:detail', 6, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/config' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'config:room-setting:detail');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, '修改房间设置', 'BUTTON', 'config:room-setting:update', 1, 1, 'ENABLED'
FROM sys_menu m
WHERE m.permission_code = 'config:room-setting:detail' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = 'config:room-setting:update');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, icon, sort, visible, status)
SELECT 0, '用户管理', 'DIRECTORY', 'User', '/user', 'user', 3, 1, 'ENABLED'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE menu_type = 'DIRECTORY' AND route_path = '/user' AND deleted = 0
);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '动态管理', 'MENU', 'UserMoment', '/user/moments', 'user/moment/index', 'user:moment:list', 1, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/user' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'user:moment:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '删除动态' menu_name, 'user:moment:delete' permission_code, 1 sort
  UNION ALL SELECT '删除评论', 'user:moment:comment-delete', 2
) x
WHERE m.permission_code = 'user:moment:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '用户反馈', 'MENU', 'UserFeedback', '/user/feedback', 'user/feedback/index', 'user:feedback:list', 2, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/user' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'user:feedback:list');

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

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, icon, sort, visible, status)
SELECT 0, '房间管理', 'DIRECTORY', 'Room', '/room', 'home', 4, 1, 'ENABLED'
WHERE NOT EXISTS (
  SELECT 1 FROM sys_menu WHERE menu_type = 'DIRECTORY' AND route_path = '/room' AND deleted = 0
);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '房间列表', 'MENU', 'RoomList', '/room/list', 'room/list/index', 'room:list', 1, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/room' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'room:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '代建房间' menu_name, 'room:create' permission_code, 1 sort
  UNION ALL SELECT '解散房间', 'room:dissolve', 2
) x
WHERE m.permission_code = 'room:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

INSERT INTO sys_menu (parent_id, menu_name, menu_type, route_name, route_path, component, permission_code, sort, visible, status)
SELECT d.id, '房间背景', 'MENU', 'RoomBackground', '/room/backgrounds', 'room/background/index', 'room:background:list', 2, 1, 'ENABLED'
FROM sys_menu d
WHERE d.menu_type = 'DIRECTORY' AND d.route_path = '/room' AND d.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_code = 'room:background:list');

INSERT INTO sys_menu (parent_id, menu_name, menu_type, permission_code, sort, visible, status)
SELECT m.id, x.menu_name, 'BUTTON', x.permission_code, x.sort, 1, 'ENABLED'
FROM sys_menu m
JOIN (
  SELECT '新增背景' menu_name, 'room:background:create' permission_code, 1 sort
  UNION ALL SELECT '编辑背景', 'room:background:update', 2
) x
WHERE m.permission_code = 'room:background:list' AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu e WHERE e.permission_code = x.permission_code);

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

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id
FROM sys_role r
JOIN sys_menu m ON m.deleted = 0
WHERE r.role_code = 'SUPER_ADMIN' AND r.deleted = 0
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.id AND rm.menu_id = m.id
  );
