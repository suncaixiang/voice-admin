# 质量基线

2026-12-08。本文件只记录现状。重复实现、超长方法、架构和并发问题没有改。

本地命令使用 JDK 21.0.13.1 与 Maven 3.9.11。`mvn -B verify` 通过。测试失败均为 0：`voice-admin-service` 13 个，`voice-admin-web` 6 个（含 `ControllerArchitectureTest`）。`voice-admin-base` 没有测试。

这次 verify 解析的是本机已经安装的 `voice-core` 构件，没有在 core 通过之后再执行 `mvn -B install`。

## 门禁

`verify` 上挂着 Checkstyle 10.21.4、PMD 7.7.0（含 CPD，最少 100 个 token）、SpotBugs 4.9.3。属性 `quality.enforce` 默认为 `true`。

存量违规按下面的粒度写入基线，规则本身开着。新文件没有对应条目。

| 工具 | 基线粒度 | 本仓库条目 |
|---|---|---|
| Checkstyle | 文件 + 检查 | 32 |
| PMD | 全类名 + 规则 | 11 个类，21 条违规 |
| CPD | 一组重复文件 | 0。100 token 下没有重复 |
| SpotBugs | 类 + 缺陷模式 | 10 个类，12 条缺陷 |

引入基线前，Checkstyle 51 条：`MissingJavadocMethod` 29，`JavadocVariable` 14，`ConstantName` 3，`UnusedImports` 2，`MissingJavadocType` 1，`JavadocStyle` 1，`IllegalThrows` 1。SpotBugs 12 条：`EQ_OVERRIDING_EQUALS_NOT_SYMMETRIC` 6，`BX_UNBOXING_IMMEDIATELY_REBOXED` 4，`EI_EXPOSE_REP` 1，`EI_EXPOSE_REP2` 1。

旧文件上同一检查或同一规则的新增违规仍被豁免。

Checkstyle 10.21.4 的 `JavadocVariable` 不接受记录组件这个 token，记录组件的字段注释没有被这条规则检查。`AdminAudit.Snapshot` 因此只被 `MissingJavadocType` 看到，类型注释仍缺，已按文件进基线。

SpotBugs 4.9 的 `Annotation` 过滤只认类上的注解。Lombok 把 `lombok.Generated` 标在方法上，所以 `EI_EXPOSE_REP`、`EI_EXPOSE_REP2` 按 `get`/`set`/`is` 方法名排除。手写的同名访问器也不会被这两条规则拦住。

ArchUnit 只断言：`@RestController` 的公开方法不把 `dataobject` 当作参数或返回类型（含泛型）。`ControllerArchitectureTest` 通过。

## 重复实现

CPD（100 token）为 0。按去掉空行和注释后的 12 行窗口扫描，`AdminMediaServiceImpl` 与 `voice-app` 的 `MediaFacade` 有 7 段重叠。两边都是：校验空文件、读字节、按场景上传、记下资源、返回对象键和地址。读失败时都抛出 `BizException`，而且没有带上 `IOException`（PMD `PreserveStackTrace`，本仓库在 `AdminMediaServiceImpl`）。这次没有抽公共实现。

账号、角色、菜单、日志仍在本仓库，没有并进 Core。

## 超长方法与复杂度

PMD 的 `NcssCount`（方法默认阈值 100）没有违规。按花括号扫描、签名行带访问修饰符的方法，没有达到 40 行的。

超过 PMD 默认阈值、已进基线、本次不改的复杂度：

| 位置 | 规则 |
|---|---|
| `AdminUserServiceImpl` 一处方法 | 圈复杂度、认知复杂度、NPath |
| `AdminMenuServiceImpl` 一处方法 | 圈复杂度、认知复杂度、NPath |
| `AdminRoleServiceImpl` 一处方法 | 圈复杂度 |
| `AdminCountryServiceImpl` 一处方法 | 圈复杂度 |

`AdminMediaServiceImpl`、`AdminMenuType`、`AdminStatus` 共 3 处新异常没有带上原异常栈。

`AdminOperationAspect` 捕获 `Throwable`。Checkstyle `IllegalThrows` 和 PMD `AvoidCatchingThrowable` 都已进基线。切面行为没有改。

`AdminViews`、`AdminMenuServiceImpl`、`AdminRoleServiceImpl` 共 4 处装箱值拆箱后又立刻装箱（`BX_UNBOXING_IMMEDIATELY_REBOXED`）。

## 架构

`ControllerArchitectureTest` 通过：Controller 的公开方法没有把 `dataobject` 暴露成对外模型。

仍留在基线里、本次不改的结构问题：

- `AdminCountryPageQuery`、`AdminSensitiveWordPageQuery`、`AdminLoginLogQuery`、`AdminOperationLogQuery`、`AdminRolePageQuery`、`AdminUserPageQuery` 覆盖了 `PageParam` 的 `equals`，SpotBugs 认为可能不对称。
- `AdminContext.Session` 的构造保存外部可变的权限集合，访问器再把同一引用交出去。
- `SysUserMapper` 有未使用的 `java.util.List` 导入，`AdminRoleServiceImpl` 有未使用的 `SysUserDO` 导入。
- `AdminContext` 有一处空 Javadoc。

## 并发

`AdminContext`、`AdminAudit` 使用 `ThreadLocal` 保存当前后台会话和操作快照。`AdminAudit.take` 读取后会 `remove`。这次没有改清理时机。

基线里没有 Redis `KEYS`、`FLUSHDB`、`FLUSHALL`。

## 未解决

- `AdminMediaServiceImpl` 与客户端 `MediaFacade` 的上传步骤仍然各写一份，读失败时丢掉了原始 `IOException`。
- 用户、菜单、角色、国家后台服务里超过复杂度阈值的方法没有拆。
- 六个分页查询的 `equals` 仍可能与 `PageParam` 不对称。
- `AdminOperationAspect` 仍抛出并捕获 `Throwable`。
- `AdminAudit.Snapshot` 缺少类型注释。`AdminContext` 的空 Javadoc、两处无用导入留在基线里。
- 记录组件字段注释不在 Checkstyle 的检查范围内。
