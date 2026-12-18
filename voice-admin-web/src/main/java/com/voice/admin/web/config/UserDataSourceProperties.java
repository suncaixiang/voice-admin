package com.voice.admin.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * voice 库连接。基础配置表在这里，不在后台库。
 *
 * @author scx
 */
@Data
@ConfigurationProperties(prefix = "voice.user-datasource")
public class UserDataSourceProperties {
    /** JDBC 地址，库名是 voice。 */
    private String url;
    /** 数据库账号。 */
    private String username;
    /** 数据库口令。 */
    private String password;
}
