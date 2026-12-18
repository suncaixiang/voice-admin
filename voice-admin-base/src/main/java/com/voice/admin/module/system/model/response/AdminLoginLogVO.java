package com.voice.admin.module.system.model.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台登录日志。
 *
 * @author scx
 */
@Data
public class AdminLoginLogVO {
    /** 日志主键。 */
    private Long id;
    /** 登录成功时的账号主键，失败可空。 */
    private Long userId;
    /** 当时填写的登录账号。 */
    private String username;
    /** 登录 IP。 */
    private String loginIp;
    /** 浏览器。 */
    private String browser;
    /** 操作系统。 */
    private String osName;
    /** SUCCESS 成功，FAILURE 失败。 */
    private String status;
    /** 失败原因。不含密码和 Token。 */
    private String failureReason;
    /** 登录时间。 */
    private LocalDateTime loginAt;
}
