package com.voice.admin.system.model;

import lombok.Data;

/**
 * 后台登录参数。账号、密码、IP 和浏览器放在一起，避免字符串传错位置。
 *
 * @author scx
 */
@Data
public class AdminLoginCommand {
    /** 登录账号。 */
    private String username;
    /** 明文密码，只用于校验。 */
    @lombok.ToString.Exclude
    private String password;
    /** 客户端 IP。 */
    private String ip;
    /** User-Agent。 */
    private String userAgent;
}
