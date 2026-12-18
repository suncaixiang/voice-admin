package com.voice.admin.system.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 账号表筛选条件。模糊条件在传入前已去掉通配符。页码由 MyBatis-Plus 的 Page 携带。
 *
 * @author scx
 */
@Data
public class SysUserPageQuery {
    /** 登录账号，模糊匹配。 */
    private String username;
    /** 姓名，模糊匹配。 */
    private String displayName;
    /** ENABLED 或 DISABLED。 */
    private String status;
    /** 角色主键。 */
    private Long roleId;
    /** 创建时间起，含。 */
    private LocalDateTime createdFrom;
    /** 创建时间止，不含。 */
    private LocalDateTime createdTo;
}
