# voice-admin

运营后台接口。端口 8081，上下文 `/admin`。

先安装 `voice-common` 和 `voice-core`。

三层：`voice-admin-base` 放请求和响应，`voice-admin-service` 放接口编排，`voice-admin-web` 放 Controller 和启动类。

```bash
mvn -B package
java -jar voice-admin-web/target/voice-admin-web-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
```

健康检查：`GET /admin/health`。
