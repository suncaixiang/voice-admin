package com.voice.admin.system.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录日志筛选条件。页码由 MyBatis-Plus 的 Page 携带。
 *
 * @author scx
 */
@Data
public class SysLoginLogQuery {
    /** 登录账号，模糊匹配。 */
    private String username;
    /** 登录 IP。 */
    private String loginIp;
    /** SUCCESS 或 FAILURE。 */
    private String status;
    /** 开始时间，含。 */
    private LocalDateTime from;
    /** 结束时间，不含。 */
    private LocalDateTime to;
}
