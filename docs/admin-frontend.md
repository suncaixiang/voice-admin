# 运营后台对接说明

本文对应仓库里的当前代码。联调前确认测试环境已部署相同版本。2026-12-16 重点回归登录失效、权限刷新、房间号解散和房间封面审核。

在线文档（部署后）：`https://api-test.aerynlabs.com/admin/doc.html`。每个需要权限的接口，说明开头是 `权限编码：`，并带扩展字段 `x-permission-code`。按钮显隐用这个编码，和 `GET /auth/permissions` 返回的字符串一致。

## 1. 约定

| 项 | 值 |
|---|---|
| 本机 | `http://127.0.0.1:8081/admin` |
| 测试 | `https://api-test.aerynlabs.com/admin` |
| 前缀 | 下文路径都要再加 `/admin` |
| 写操作 | 只用 `POST`，没有 `PUT`、`DELETE` |
| 请求体 | `Content-Type: application/json` |
| 登录凭证 | `Authorization: Bearer {token}` |
| 跨域 | 测试和本机放行 `http://127.0.0.1`、`http://localhost` 的任意端口。生产不放行。不要开 Cookie 凭证 |
| 时间 | UTC+3，例如 `2026-12-05T14:00:00` |
| 分页 | `page` 从 1 开始，缺省 1。`size` 缺省 20 |

已有 GET 查询的 `page`、`size` 和筛选条件放在 URL。新增的用户反馈查询使用 POST，分页和筛选条件放在 JSON 请求体中。浏览器页面直接请求 `https://api-test.aerynlabs.com/admin`，不要先走 `http://`。

成功时 HTTP 2xx，业务码 `code` 为 `0`：

```json
{
  "code": 0,
  "message": "ok",
  "data": {},
  "requestId": "请求编号"
}
```

失败时 HTTP 状态和业务码同时存在。以 `code` 和 `message` 为准。校验失败时 `message` 是「字段名 + 原因」，业务码 `40000`。

| code | HTTP | 含义 |
|---|---|---|
| 40000 | 400 | 参数不正确 |
| 40100 | 401 | 未登录或登录已失效 |
| 40101 | 401 | 账号或密码不正确 |
| 40102 | 401 | 未带 Token |
| 40103 | 401 | Token 无效或已过期 |
| 40300 | 403 | 没有该权限，或必须先改密码 |
| 40400 | 404 | 记录不存在 |
| 40900 | 409 | 冲突，例如编码已存在 |
| 40903 | 409 | 已经创建过房间 |
| 42900 | 429 | 登录失败过多 |
| 50000 | 500 | 服务器错误 |
| 50300 | 503 | 登录存储不可用 |

分页 `data`：

```json
{
  "items": [],
  "total": 0,
  "page": 1,
  "size": 20
}
```

没有返回体的写操作，`data` 为 `null`。

## 2. 登录和权限

从旧版登录存储切换后，旧版 Token 不再续用。改密、重置、停用或删除账号后原凭证失效，重新启用也须重新登录。Token 有效期 2 小时（`expiresIn` 为 `7200`）。已认证请求返回 HTTP 400 以下会把有效期重新算成 2 小时。

已登录页面收到 `40100`、`40102` 或 `40103` 时，清理本地凭证、菜单和权限，返回后台登录页。后台没有 App 的刷新流程。角色或菜单授权变更后重新拉取 `GET /auth/profile`、`GET /auth/menus` 和 `GET /auth/permissions`。`40300` 也可能是业务限制，按提示处理，不要统一退出登录。

`mustChangePassword` 为 `true` 时，只能调用修改密码、退出、当前账号。其他接口返回 `40300`，提示先修改密码。修改密码成功后，该账号全部 Token 失效，需要重新登录。

超级管理员角色 `SUPER_ADMIN` 跳过权限校验。普通账号按 `GET /auth/permissions` 的编码控制按钮。

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/auth/login` | 无 | 登录 |
| POST | `/auth/logout` | 登录 | 退出，当前 Token 作废 |
| GET | `/auth/profile` | 登录 | 当前账号和角色 |
| GET | `/auth/menus` | 登录 | 侧边栏。只有目录和页面，没有按钮 |
| GET | `/auth/permissions` | 登录 | 权限编码数组，含按钮。用来显隐操作 |
| POST | `/auth/password` | 登录 | 修改自己的密码 |

登录请求：

```json
{ "username": "admin", "password": "密码" }
```

登录响应 `data`：

| 字段 | 说明 |
|---|---|
| tokenType | 固定 `Bearer` |
| token | 放到 Authorization |
| expiresIn | 秒 |
| mustChangePassword | `true` 时先去改密码 |

当前账号 `data`：`id`、`username`、`displayName`、`status`（`ENABLED` / `DISABLED`）、`mustChangePassword`、`protectedAdmin`、`roles`。

修改密码：

```json
{ "oldPassword": "原密码", "newPassword": "8到64位" }
```

## 3. 前端菜单

侧边栏用 `GET /auth/menus`，不要写死。菜单种子在 `voice-admin/docs/sys-rbac.sql`，执行后超级管理员能看到下面这些页面。按钮不在这棵树里，用权限编码控制。

| 目录 | 页面 | routeName | routePath | component | 页面权限 |
|---|---|---|---|---|---|
| 系统设置 `/system` | 后台账号 | SystemUser | `/system/users` | `system/user/index` | `system:user:list` |
| | 角色管理 | SystemRole | `/system/roles` | `system/role/index` | `system:role:list` |
| | 菜单权限 | SystemMenu | `/system/menus` | `system/menu/index` | `system:menu:list` |
| | 登录日志 | SystemLoginLog | `/system/logs/login` | `system/log/login` | `system:login-log:list` |
| | 操作日志 | SystemOperationLog | `/system/logs/operation` | `system/log/operation` | `system:operation-log:list` |
| 基础配置管理 `/config` | 屏蔽词管理 | ConfigSensitiveWord | `/config/sensitive-words` | `config/sensitive-word/index` | `config:sensitive-word:list` |
| | 用户设置 | ConfigUserSetting | `/config/user-settings` | `config/user-setting/index` | `config:user-setting:detail` |
| | 房间设置 | ConfigRoomSetting | `/config/room-settings` | `config/room-setting/index` | `config:room-setting:detail` |
| | 国家配置 | ConfigCountry | `/config/countries` | `config/country/index` | `config:country:list` |
| | 图片审核 | ConfigMediaReview | `/config/media-reviews` | `config/media-review/index` | `config:media-review:list` |
| | Banner 管理 | ConfigBanner | `/config/banners` | `config/banner/index` | `config:banner:list` |
| 用户管理 `/user` | 动态管理 | UserMoment | `/user/moments` | `user/moment/index` | `user:moment:list` |
| | 用户反馈 | UserFeedback | `/user/feedback` | `user/feedback/index` | `user:feedback:list` |
| | [举报管理](../../voice-app/voice-app-web/docs/report.md#运营后台) | UserReport | `/user/report` | `user/report/index` | `user:report:list` |
| | 处理举报 | | | | `user:report:handle` |
| 房间管理 `/room` | 房间列表 | RoomList | `/room/list` | `room/list/index` | `room:list` |
| | 房间背景 | RoomBackground | `/room/backgrounds` | `room/background/index` | `room:background:list` |
| | 解散申请 | RoomDissolve | `/room/dissolve` | `room/dissolve/index` | `room:dissolve:list` |

目录图标：系统设置为 `setting`，基础配置管理为 `control`，用户管理为 `user`，房间管理为 `home`。

菜单节点字段：`id`、`parentId`、`menuName`、`menuType`（`DIRECTORY` 目录，`MENU` 页面，`BUTTON` 按钮）、`routeName`、`routePath`、`component`、`icon`、`permissionCode`、`sort`、`visible`（1 显示，0 隐藏）、`status`、`remark`、`children`。

## 4. 系统设置

### 4.1 后台账号

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/system/users/list` | `system:user:list` |
| GET | `/system/users/{id}/detail` | `system:user:list` |
| POST | `/system/users/create` | `system:user:create` |
| POST | `/system/users/{id}/update` | `system:user:update` |
| POST | `/system/users/{id}/status` | `system:user:change-status` |
| POST | `/system/users/{id}/delete` | `system:user:delete` |
| POST | `/system/users/{id}/roles` | `system:user:assign-role` |
| POST | `/system/users/{id}/password` | `system:user:reset-password` |
| GET | `/system/users/{id}/role-list` | `system:user:list` |

列表筛选（query）：`username`、`displayName`、`status`、`roleId`、`createdFrom`、`createdTo`，加上 `page`、`size`。

账号字段：`id`、`username`、`displayName`、`status`、`remark`、`lastLoginAt`、`lastLoginIp`、`mustChangePassword`、`created`、`roles`。

新建和编辑：

```json
{
  "username": "operator",
  "password": "8到64位",
  "displayName": "姓名",
  "remark": ""
}
```

`username` 为 4 到 64 位字母、数字或下划线，只在新建时使用。编辑时忽略 `username` 和 `password`。`displayName` 必填，最长 64。

启用停用：`{ "status": "ENABLED" }` 或 `DISABLED`。

分配角色，整组替换：`{ "ids": [1, 2] }`。空数组表示清空。

重置密码：`{ "password": "8到64位" }`。对方下次登录必须改密码。

### 4.2 角色

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/system/roles/list` | `system:role:list` |
| GET | `/system/roles/{id}/detail` | `system:role:list` |
| POST | `/system/roles/create` | `system:role:create` |
| POST | `/system/roles/{id}/update` | `system:role:update` |
| POST | `/system/roles/{id}/status` | `system:role:update` |
| POST | `/system/roles/{id}/delete` | `system:role:delete` |
| POST | `/system/roles/{id}/authorize` | `system:role:authorize` |
| GET | `/system/roles/{id}/permissions` | `system:role:list` |
| GET | `/system/roles/{id}/users` | `system:role:list` |

列表筛选：`roleName`、`roleCode`、`status`，加上分页。

角色字段：`id`、`roleName`、`roleCode`、`status`、`sort`、`remark`、`protectedRole`、`created`。`protectedRole` 为 `true` 的超级管理员角色不能改、不能停、不能删。

新建和编辑：

```json
{
  "roleName": "运营",
  "roleCode": "OPERATOR",
  "sort": 10,
  "remark": ""
}
```

`roleCode` 为 2 到 64 位大写字母、数字或下划线，只在新建时使用。编辑不改编码。

分配权限的 `ids` 是菜单主键，包含目录、页面和按钮，整组替换。先用菜单树接口拿全部节点，再提交勾选的 `id`。`GET /{id}/permissions` 返回该角色已有的菜单节点，含按钮。

### 4.3 菜单

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/system/menus/tree` | `system:menu:list` |
| GET | `/system/menus/{id}/detail` | `system:menu:list` |
| POST | `/system/menus/create` | `system:menu:create` |
| POST | `/system/menus/{id}/update` | `system:menu:update` |
| POST | `/system/menus/{id}/status` | `system:menu:update` |
| POST | `/system/menus/{id}/delete` | `system:menu:delete` |

这棵树含按钮，给角色授权页面使用。侧边栏仍用 `/auth/menus`。

保存：

```json
{
  "parentId": 0,
  "menuName": "国家配置",
  "menuType": "MENU",
  "routeName": "ConfigCountry",
  "routePath": "/config/countries",
  "component": "config/country/index",
  "icon": "",
  "permissionCode": "config:country:list",
  "sort": 3,
  "visible": 1,
  "status": "ENABLED",
  "remark": ""
}
```

`menuType` 为 `DIRECTORY`、`MENU` 或 `BUTTON`。按钮必须填 `permissionCode`。`parentId` 为 `0` 表示根。`visible`：1 显示，0 隐藏。

### 4.4 日志

登录日志 `GET /system/logs/login`，权限 `system:login-log:list`。

筛选：`username`、`loginIp`、`status`（`SUCCESS` / `FAILURE`）、`from`、`to`，加上分页。

字段：`id`、`userId`、`username`、`loginIp`、`browser`、`osName`、`status`、`failureReason`、`loginAt`。

操作日志 `GET /system/logs/operation`，权限 `system:operation-log:list`。

筛选：`username`、`module`、`result`（`SUCCESS` / `FAILURE`）、`from`、`to`，加上分页。

字段：`id`、`operatorId`、`operatorUsername`、`module`、`operationType`（`CREATE` / `UPDATE` / `DELETE`）、`description`、`targetId`、`httpMethod`、`requestUri`、`requestId`、`beforeData`、`afterData`、`clientIp`、`result`、`failureReason`、`elapsedMillis`、`operatedAt`。

## 5. 基础配置

这些数据在业务库，不在后台账号库。屏蔽词、用户设置、房间设置、国家和 Banner 保存后，APP 使用的缓存会清掉。

### 5.1 屏蔽词

增删改成功后服务端自动通知各端全量刷新词库，后台无需额外调用同步接口。

匹配时不区分阿语和英语，也不区分大小写。类型只给后台分类。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/config/sensitive-words/list` | `config:sensitive-word:list` |
| GET | `/config/sensitive-words/{id}/detail` | `config:sensitive-word:list` |
| POST | `/config/sensitive-words/create` | `config:sensitive-word:create` |
| POST | `/config/sensitive-words/{id}/update` | `config:sensitive-word:update` |
| POST | `/config/sensitive-words/{id}/delete` | `config:sensitive-word:delete` |

列表筛选：`word`（模糊）、`wordType`（`ARABIC` 或 `ENGLISH`，空表示全部），加上分页。

字段：`id`、`wordType`、`word`、`created`、`modified`。

保存：

```json
{ "wordType": "ENGLISH", "word": "最长128个字符" }
```

同一类型下相同的词不能重复。

### 5.2 用户设置

全表只有一行，支持查看和全量修改。没有新增、删除接口。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/config/user-settings/detail` | `config:user-setting:detail` |
| POST | `/config/user-settings/update` | `config:user-setting:update` |

**保存时下列 9 个请求字段全部必填。** 即使只改一个上限，也要同时提交其余上限和五个图片对象键。缺字段、传 `null`、传空串或纯空白图片键都会返回 HTTP 400，业务码 `40000`，本次修改不生效。

| 字段 | 用途 | 校验 |
|---|---|---|
| `deviceRegisterLimit` | 同一设备注册上限 | 整数，至少 1 |
| `ipRegisterLimit` | 同一 IP 注册上限 | 整数，至少 1 |
| `followingLimit` | 关注人数上限 | 整数，至少 1 |
| `friendLimit` | 好友人数上限 | 整数，至少 1 |
| `defaultBackgroundKey` | 个人背景默认图 | 已上传的运营图片键，最长 128 个字符 |
| `defaultMomentKey` | 动态默认图 | 已上传的运营图片键，最长 128 个字符 |
| `defaultAvatarMaleKey` | 男生默认头像 | 已上传的运营图片键，最长 128 个字符 |
| `defaultAvatarFemaleKey` | 女生默认头像 | 已上传的运营图片键，最长 128 个字符 |
| `defaultAvatarUndisclosedKey` | 未透露性别时的默认头像 | 已上传的运营图片键，最长 128 个字符 |

1. 打开页面时用详情接口回填所有字段。详情还返回 `id`（固定为 1）、`created`、`modified` 和五个对应的 `*Url` 展示地址，这些字段不需要提交。
2. 未更换的图片直接回传原 `*Key`。历史配置缺图或更换图片时，先调用 `POST /media/images/upload`，`scene` 取 `ADMIN`，再把返回的 `objectKey` 填入对应字段。图片 URL、用户上传的图片键或未登记的键无法保存。
3. 所有字段校验通过后提交完整表单。旧页面若只提交改动字段，需要同步更新。校验失败时保留表单并提示服务端返回的 `message`，例如 `defaultBackgroundKey 默认背景图对象键不能为空`。

以下保存示例中的图片键需要替换为当前环境已上传的对象键。

```json
{
  "deviceRegisterLimit": 5,
  "ipRegisterLimit": 10,
  "defaultBackgroundKey": "admin/20261208/dddddddddddddddddddddddddddddddd.png",
  "defaultMomentKey": "admin/20261208/eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee.png",
  "defaultAvatarMaleKey": "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png",
  "defaultAvatarFemaleKey": "admin/20261208/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.png",
  "defaultAvatarUndisclosedKey": "admin/20261208/cccccccccccccccccccccccccccccccc.png",
  "followingLimit": 1000,
  "friendLimit": 500
}
```

没有可见头像时，按用户性别选择默认图，未透露性别时用 `defaultAvatarUndisclosedKey`。背景图使用 `defaultBackgroundKey`，动态使用 `defaultMomentKey`。房间封面移至第 5.6 节的房间设置表单。

### 5.3 国家配置

不能删除。停用后 APP 列表不再返回，已经写在用户资料里的国家代码保留。旗帜先用图片上传接口，`scene` 取 `ADMIN`，再把返回的 `objectKey` 交给保存接口。库里存对象键。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/config/countries/list` | `config:country:list` |
| GET | `/config/countries/{id}/detail` | `config:country:list` |
| POST | `/config/countries/create` | `config:country:create` |
| POST | `/config/countries/{id}/update` | `config:country:update` |

列表筛选：`name`（模糊）、`alpha2`、`dialCode`（不要加号）、`enabled`（1 启用，0 停用，空表示全部），加上分页。排序按 `sort` 从小到大。列表包含停用国家。

字段：`id`、`name`、`alpha2`、`alpha3`、`numericCode`、`dialCode`、`flagKey`、`flagUrl`、`enabled`、`sort`、`created`、`modified`。`flagKey` 是库存的对象键，`flagUrl` 由它拼出，只用于展示。

保存：

```json
{
  "name": "沙特阿拉伯",
  "alpha2": "SA",
  "alpha3": "SAU",
  "numericCode": "682",
  "dialCode": "966",
  "flagKey": "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png",
  "enabled": 1,
  "sort": 0
}
```

规则：

- `name` 最长 64。
- `alpha2` 两位字母，`alpha3` 三位字母。服务端会转成大写。
- `numericCode` 三位数字，保留前导零，按字符串提交。
- `dialCode` 1 到 4 位数字，不含加号。多个国家可以共用同一个区号。
- `flagKey` 是上传接口 `scene=ADMIN` 返回的 `objectKey`。新增必填。编辑不传则保留原来的旗帜，传了就换成这张图。库里只存这个键。列表和详情同时返回 `flagUrl`，那是用键拼出的展示地址。
- `enabled` 只能是 0 或 1。
- `sort` 必填，小的排在前面。
- 二位代码、三位代码、数字代码各自不能重复。

### 5.4 图片审核

待审场景包含头像、背景图、动态图和房间封面。机审异步执行，机审通过、拒绝、尚未完成或不可用时均可人工审核。机审通过即可展示，人工通过可纠正机审拒绝，人工拒绝立即撤回原图。人工定案后，迟到的机审结果只留档。动态和房间沿用各自的业务通知。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/config/media-reviews/list` | `config:media-review:list` |
| POST | `/config/media-reviews/decide` | `config:media-review:decide` |

列表只有分页，没有筛选。按审核记录从新到旧。`machineStatus` 表示机审结论（`PENDING`、`PASS`、`REJECT`、`UNAVAILABLE`），`humanStatus` 表示人工进度（当前列表中为 `PENDING`），`effectiveStatus` 表示单图生效状态（`PENDING`、`PASSED`、`REJECTED`）。详见[图片审核展示](../../voice-app/voice-app-web/docs/image-review.md)。

字段为 `id`、`userId`、`scene`（`AVATAR`、`BACKGROUND`、`MOMENT` 或 `ROOM_COVER`）、`momentId`、`objectKey`、`url`、`created`。审核请求提交审核记录 `id`。`momentId` 只在动态图有值。

`url` 用于预览待审图片。`userId` 有值时为 8 位用户号。`ROOM_COVER` 的 `userId` 和 `momentId` 均可为空，无房间跳转字段，按“房间封面”展示并隐藏用户和动态跳转。普通房间列表在替换待审时展示旧公开图或默认图，拒绝后展示默认图。

通过和拒绝走同一个接口。`passed` 为 `true` 表示通过，`false` 表示拒绝。一次 1 到 100 条，同一批使用同一个结论，重复的主键只处理一次。

```json
{ "ids": [1, 2], "passed": true, "message": "可选，最长128个字符" }
```

头像和个人背景待审时本人看新图，其他人看旧公开图或默认图。通过后公开新图，拒绝后展示当前默认图。动态待审时仅作者可见全部原图。全部审完后拒绝位显示默认图，无正文且全部被拒绝时整帖隐藏。换图已取消或已人工定案时整批失败，刷新列表后再操作。

审核时记录已无效可能返回 `40000`，并发更新冲突可能返回 `40900`。整批失败后保留提示，重新加载待审列表再选择，不自动重放原批次。

### 5.5 Banner

不能删除。停用后，或还没到开始时间、已经过了结束时间，APP 不再返回。一条 Banner 只属于一个位置，首页和发现页都要展示时建两条。图片先用上传接口，`scene` 取 `ADMIN`，再把返回的 `objectKey` 交给保存接口。库里存对象键。Banner 图不进用户图片审核。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/config/banners/list` | `config:banner:list` |
| GET | `/config/banners/{id}/detail` | `config:banner:list` |
| POST | `/config/banners/create` | `config:banner:create` |
| POST | `/config/banners/{id}/update` | `config:banner:update` |

列表筛选：`placement`（`HOME` 首页，`DISCOVER` 发现页，空表示全部）、`enabled`（1 启用，0 停用，空表示全部），加上分页。排序按 `sort` 从小到大，相同序号再按主键。列表包含未生效和停用的记录。

字段：`id`、`placement`、`title`、`imageKey`、`imageUrl`、`jumpType`、`pageCode`、`jumpTarget`、`enabled`、`sort`、`startAt`、`endAt`、`created`、`modified`。`imageKey` 是库存的对象键，`imageUrl` 由它拼出，只用于展示。`jumpTarget` 是库存的那一个跳转目标：房间号、8 位用户号或 https 地址，含义看 `jumpType` 和 `pageCode`。

保存：

```json
{
  "placement": "HOME",
  "title": "首页活动",
  "imageKey": "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png",
  "jumpType": "INTERNAL",
  "pageCode": "ROOM",
  "jumpTarget": "1001",
  "enabled": 1,
  "sort": 0,
  "startAt": "2026-12-08T00:00:00",
  "endAt": null
}
```

规则：

- `placement` 只能是 `HOME` 或 `DISCOVER`。
- `title` 最长 64，只给后台列表辨认，客户端不返回。
- `imageKey` 是上传接口 `scene=ADMIN` 返回的 `objectKey`。新增必填。编辑不传则保留原来的图，传了就换成这张图。库里只存这个键。
- `jumpType` 只能是 `INTERNAL`、`EMBEDDED_H5`、`EXTERNAL`。`INTERNAL` 必须带 `pageCode`，目前是 `ROOM` 或 `PROFILE`。两种 H5 不能带 `pageCode`。
- `jumpTarget` 最长 512。房间存房间号，最长 32，不检查房间是否存在。个人主页存 8 位用户号，已注销不能保存，封禁可以。两种 H5 存公网 https，不接受 http、内网和云元数据地址。编辑不传则保留原来的目标。
- `enabled` 只能是 0 或 1。
- `sort` 必填，小的排在前面。
- `startAt`、`endAt` 按 GMT+3。空表示这一端不限制。两端都填时，结束时间必须晚于开始时间。编辑时不传会清空这一端，要保留原来的时间就再次提交原值。

客户端 `GET /app/banners?placement=HOME` 或 `DISCOVER`，不需要登录。只返回当前生效的记录。每项是 `id`、`imageUrl`、`jumpType`、`pageCode`、`jumpTarget`。`jumpTarget` 和库里同一个字段。

### 5.6 房间设置

菜单位于「基础配置管理 → 房间设置」。查询和保存分开授权。以下路径已包含后台前缀。

| 操作 | POST 路径 | 权限 |
|---|---|---|
| 查询，无请求体 | `/admin/config/room-settings/detail` | `config:room-setting:detail` |
| 保存，JSON 请求体 | `/admin/config/room-settings/update` | `config:room-setting:update` |

| 字段 | 保存时 | 表单说明 |
|---|---|---|
| `defaultRoomCoverKey` | 必填 | 已上传的 `ADMIN` 场景对象键，最长 128 字符。未更换也回传原键 |
| `defaultRoomCoverUrl` | 仅查询 | 预览图地址。迁移前未配置时显示上传入口 |
| `adminLimit` | 必填 | 每房管理员人数上限，正整数，默认 10，可设为大于 10 的值，房主不占名额 |
| `defaultSeatCount` | 必填 | 2、6、12、24 中选一个整数，初始 12 |
| `defaultSeatMode` | 选填 | `FREE` 自由上麦、`QUEUE` 排麦。初始 `FREE`，省略时保留当前设置 |
| `defaultQueueMode` | 必填 | `AUTO` 自动批准、`MANUAL` 手动批准。初始 `AUTO`，自由上麦时也要回传配置 |

保存示例中的封面键应换成当前环境实际上传的对象键。

```json
{
  "defaultRoomCoverKey": "admin/20261217/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png",
  "adminLimit": 10,
  "defaultSeatCount": 12,
  "defaultSeatMode": "FREE",
  "defaultQueueMode": "AUTO"
}
```

保存成功返回 `code=0`，`data` 为空。刷新详情回显最新值。默认封面用于无可见封面或新封面被拒的房间。麦位配置仅影响后续 App 建房和后台代建。下调管理员人数不会移除已有管理员，达到上限后无法新增。

## 6. 用户管理

### 6.1 动态

列表含全部状态。App 广场只看 `COMPLETED`；个人主页看未删除（`PENDING` + `COMPLETED`）。作者账号已不存在的动态不返回，避免 `userId` 为空；已注销用户的帖仍返回。运营删除写入 `deletedByType=ADMIN` 和当前后台账号主键，并记操作日志。后台和客户端不是同一套字段：客户端有关注、点赞、在线和头像，后台没有。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/user/moments/list` | `user:moment:list` |
| POST | `/user/moments/{id}/delete` | `user:moment:delete` |
| GET | `/user/moments/{id}/comments` | `user:moment:list` |
| POST | `/user/moments/comments/{commentId}/delete` | `user:moment:comment-delete` |

列表筛选（query）：`userId`（8 位用户号）、`status`（`PENDING` / `COMPLETED` / `DELETED`，空表示全部），加上 `page`、`size`。按主键从新到旧。

动态字段：`id`、`userId`、`nickname`、`content`、`images`、`status`、`deletedAt`、`deletedByType`、`deletedById`、`created`。不返回关注、点赞数、评论数、作者头像。已删时才有删除人字段。

`images` 每项：`sort`、`objectKey`、`url`、`status`（`PENDING` / `PASSED` / `REJECTED`）。拒绝位的 `url` 是默认动态图。

评论字段：`id`、`momentId`、`userId`、`nickname`、`content`、`parentId`、`replyToUserId`、`status`（`NORMAL` / `DELETED`）、`deletedAt`、`deleteRole`（`SELF` / `MOMENT_OWNER` / `ADMIN`）、`deletedById`、`created`。不返回头像。已删时才有删除人字段。评论人账号已不存在的不返回。`SELF`、`MOMENT_OWNER` 的 `deletedById` 是 8 位用户号，`ADMIN` 是后台账号主键。评论只两级：一级评论 `parentId` 为空，回复一律挂在一级评论上，`parentId` 是那条一级评论。`replyToUserId` 是用户点到的那条评论的作者。删一级评论会同时软删挂在它下面的回复；删回复只删这一条。

### 6.2 用户反馈

在「用户管理 → 用户反馈」查看已提交的反馈，包含已登录游客的反馈。最新记录排在最前。正文和附件均免审核，列表已经包含完整内容。详情弹窗直接使用当前行数据，页面只提供查询和附件预览。

| 对接项 | 值 |
|---|---|
| 类型选项 | `POST /admin/user/feedback/issue-types`，无需请求体 |
| 反馈列表 | `POST /admin/user/feedback/list`，已包含 `/admin` 前缀 |
| 请求头 | `Authorization: Bearer {adminToken}` 和 `Content-Type: application/json`，使用后台登录凭证 |
| 权限 | `user:feedback:list` |
| 页面 | 路由名 `UserFeedback`，路径 `/user/feedback`，组件 `user/feedback/index` |

**请求参数**

进入页面时可并行请求类型选项和反馈列表。类型接口返回的 `data` 是有序数组，单项例如 `{"issueType":"VOICE_ROOM","label":"语音房"}`。下拉框显示 `label`，选中后传 `issueType`，选择「全部」时省略该字段。

分页和筛选条件放在 JSON 请求体中。查询全部反馈的第一页传 `{}`，不能省略请求体。仅支持按问题类型筛选。切换类型时建议回到第一页。

| 字段 | 类型 | 必填 | 约定 |
|---|---|---|---|
| `page` | integer | 否 | 从 1 开始，缺省或小于 1 时取 1 |
| `size` | integer | 否 | 缺省 20，小于 1 时取 1，大于 100 时取 100 |
| `issueType` | string | 否 | 传下表中的大写代码。精确匹配，留空取消筛选 |

按问题类型筛选

```json
{
  "page": 1,
  "size": 20,
  "issueType": "VOICE_ROOM"
}
```

| `issueType` | App 显示文案 | 运营后台 |
|---|---|---|
| `LOGIN_REGISTRATION` | Login & Registration | 登录与注册 |
| `VOICE_ROOM` | Voice Room | 语音房 |
| `CHAT` | Chat | 聊天 |
| `RECHARGE` | Recharge | 充值 |
| `SECURITY` | Security | 账号安全 |
| `USER_EXPERIENCE` | User Experience | 使用体验 |
| `LAG_CRASH` | Lag/App Crashes | 卡顿或闪退 |
| `SUGGESTIONS` | Suggestions | 意见建议 |

成功响应示例

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "items": [
      {
        "id": 21,
        "userId": "01234567",
        "issueType": "VOICE_ROOM",
        "description": "进房后听不到声音",
        "whatsapp": "0012345678",
        "appVersion": "1.2.3",
        "platform": "ANDROID",
        "deviceModel": "SM-S928B",
        "osVersion": "15",
        "language": "ar",
        "created": "2026-12-17T10:15:30",
        "urlList": [
          "https://cdn.example.invalid/feedback/20261217/0123456789abcdef0123456789abcdef.png",
          "https://cdn.example.invalid/feedback/20261217/abcdef0123456789abcdef0123456789.mov"
        ]
      }
    ],
    "total": 1,
    "page": 1,
    "size": 20
  },
  "requestId": "feedback-list-example"
}
```

**列表与预览**

HTTP 2xx 且 `code = 0` 表示成功。`data.items` 是当前页数组，无记录时为 `[]`。`total` 是符合条件的总条数，`page` 和 `size` 是实际页码和每页条数。

| `data.items[]` 字段 | 类型 | 展示约定 |
|---|---|---|
| `id` | integer | 反馈记录编号，可用作表格行标识 |
| `userId` | string 或 null | 未登录反馈时显示「未登录」，禁用用户跳转。有值时保留前导零 |
| `issueType` | string | 按后台类型选项映射中文文案，未匹配时显示原代码 |
| `description` | string | 以纯文本展示，保留换行，不解析 HTML |
| `whatsapp` | string 或 null | 未填写时可显示「—」。保留前导零，不转为数字 |
| `appVersion` | string 或 null | 提交反馈时的 App 版本号 |
| `platform` | string 或 null | 手机平台，`IOS` 或 `ANDROID` |
| `deviceModel` | string 或 null | 手机机型，按原文展示 |
| `osVersion` | string 或 null | 操作系统版本，保留完整版本字符串 |
| `language` | string 或 null | 提交时的客户端语言标签 |
| `created` | string | 提交时间，UTC+3，示例字符串未附时区，不能直接当成 UTC |
| `urlList` | string[] | 图片和视频的完整地址，按提交顺序排列，最多 3 项。纯文字反馈为 `[]` |

- 建议将上述五项合并在「客户端环境」列，按纯文本渲染。每个字段均可为空，缺失时显示「—」。匿名反馈也可展示设备信息，无需查询账号。列表请求及筛选条件不变。
- 遍历 `urlList`，按 URL 路径的扩展名选择预览方式。`.mp4` 和 `.mov` 使用视频播放器，其余按图片展示。浏览器无法预览时可提供打开原文件的入口。
- 直接使用返回的地址，不拼接域名，不向文件地址转发后台登录头。请勿在日志中记录附件链接。
- 超级管理员可直接查看。其他角色在角色管理中分配「用户管理 → 用户反馈」后刷新菜单和权限。无需展示审核、处理状态或回复按钮。

**异常处理**

| 情况 | 处理建议 |
|---|---|
| HTTP 400 / `40000` | 检查问题类型和 JSON 请求体。保留筛选条件并显示 `message` |
| HTTP 401 / `40100`、`40102`、`40103` | 清理后台登录态并返回后台登录页 |
| 列表接口 HTTP 403 / `40300` | 检查查看权限或强制改密提示。不要反复重试 |
| 单个附件链接返回 HTTP 403 | 保留列表和后台登录态，检查 CDN 对 `feedback/` 目录的分发配置 |

排查问题时提供请求路径、时间、`code` 和 `requestId`。不要将登录凭证、联系方式、反馈原文和附件链接写入日志或埋点。

## 7. 房间管理

数据在业务库。客户端一人一间，解散后不能再创建。后台无未解散房间时可代建。背景只从本图库选，停用不删除。封面走用户上传 `ROOM_COVER` 并审核；后台代建封面可空。

### 7.1 房间列表

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/room/list` | `room:list` |
| POST | `/room/create` | `room:create` |
| POST | `/room/{roomNo}/dissolve` | `room:dissolve` |
| POST | `/room/dissolve/list` | `room:dissolve:list` |
| POST | `/room/dissolve/review` | `room:dissolve:review` |

列表筛选（query）：`ownerUserId`（8 位用户号）、`status`（`ACTIVE` / `DISSOLVED`，空表示全部），加上 `page`、`size`。按主键从新到旧。含已解散。

字段：`roomNo`、`ownerUserId`、`roomName`、`coverKey`、`coverUrl`、`backgroundKey`、`backgroundUrl`、`introduction`、`countryCode`、`accessType`、`seatCount`、`seatMode`、`queueMode`、`status`、`dissolvedAt`、`created`、`modified`。没有封面或背景时对应地址为空。

代建：

```json
{
  "ownerUserId": "37261948",
  "roomName": "Night Talk",
  "coverKey": null,
  "backgroundKey": "admin/20261215/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.jpg",
  "introduction": "late night"
}
```

`ownerUserId`、`roomName` 必填。封面、背景、简介可空。该用户已有 `ACTIVE` 房间时返回 `40903`。资料未完成返回 `40310`。背景必须是启用中的图库对象键。

解散使用列表返回的 7 位字符串 `roomNo`，保留前导零。示例为 `POST /admin/room/4829173/dissolve`，无请求体。仅有 `room:dissolve` 权限且房间为 `ACTIVE` 时展示按钮。后台使用后台 Token，无需 App 的 `X-Room-Session-Id`。成功后刷新列表，已解散再解散会失败。有待审申请时，直接解散同步结束该申请。

「解散申请」页面按 `roomNo`、`reviewStatus` 筛选。新增 `OWNER_CANCELLED`（房主注销）筛选和展示，显示系统备注，审核人为空，仅 `PENDING` 展示审核按钮。房主注销时若无待审申请，不新增申请记录。运营通过和拒绝共用审核接口，按申请 `id` 处理。满 48 小时仍未处理时自动通过。完整请求、响应及状态见[房间解散申请对接](../../voice-app/voice-app-web/docs/room-dissolve.md)。

### 7.2 房间背景

不能删除。停用后 APP 不再返回，已选过该图的房间仍保留原来的对象键。图片先用上传接口，`scene` 取 `ADMIN`，再把返回的 `objectKey` 交给保存接口。库里存对象键。

| 方法 | 路径 | 权限 |
|---|---|---|
| GET | `/room/backgrounds/list` | `room:background:list` |
| POST | `/room/backgrounds/create` | `room:background:create` |
| POST | `/room/backgrounds/{id}/update` | `room:background:update` |

列表筛选：`enabled`（1 启用，0 停用，空表示全部），加上分页。排序按 `sort` 从小到大，相同序号再按主键。

字段：`id`、`name`、`objectKey`、`imageUrl`、`enabled`、`sort`、`created`、`modified`。

保存：

```json
{
  "name": "Night",
  "objectKey": "admin/20261215/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.jpg",
  "enabled": 1,
  "sort": 0
}
```

`name` 最长 64。`objectKey` 新增必填，编辑不传则保留原来的图。`enabled` 只能是 0 或 1。

## 8. 图片上传

只需要登录，没有单独的权限编码。表单提交，不是 JSON。

`POST /media/images/upload`

| 字段 | 位置 | 说明 |
|---|---|---|
| scene | 表单字段 | 只取 `ADMIN`。旗帜、Banner、用户默认图、房间背景都用这个场景，不区分用途，不审核 |
| file | 文件 | 按文件头识别图片，每次一张，最大 50 MiB（52,428,800 字节） |

整份 multipart 请求最多 52 MiB。文件超限时提示重新选择图片，服务端参数错误码为 `40000`。上传繁忙（`40901`）时保留文件，稍后重试。

成功时 `data`：

```json
{
  "objectKey": "admin/20261207/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.jpg",
  "url": "https://dw9ce6vn4ihnf.cloudfront.net/admin/20261207/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.jpg"
}
```

上传接口不修改账号、动态、国家、Banner、用户设置或房间。国家、Banner、用户设置、房间设置和房间背景保存时都带上 `ADMIN` 返回的 `objectKey`，不要带 `url`。

## 9. 健康检查

`GET /admin/health` 不需要登录。`data` 为 `UP` 表示进程可以处理请求。

## 管理员保留规则

角色停用、账号删除、停用和重新授权后，至少保留一个启用的受保护管理员账号。若变更会导致人数为零，返回 `40300`，本次变更回滚。页面应还原开关或勾选状态并显示服务端提示。权限变更提交后，下一次请求使用新的权限版本。
