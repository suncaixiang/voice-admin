package com.voice.admin.module.system.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台账号。
 *
 * @author scx
 */
@Data
@Schema(description = "后台账号")
public class AdminUserVO {
    /** 账号主键。 */
    private Long id;
    /** 登录账号。 */
    private String username;
    /** 姓名。 */
    private String displayName;
    /** ENABLED 启用，DISABLED 停用。 */
    private String status;
    /** 备注。 */
    private String remark;
    /** 最近登录时间。 */
    private LocalDateTime lastLoginAt;
    /** 最近登录 IP。 */
    private String lastLoginIp;
    /** 为 true 时需要先修改密码。 */
    private Boolean mustChangePassword;
    /** 创建时间，UTC+3。 */
    private LocalDateTime created;
    /** 当前绑定的角色。 */
    private List<AdminRoleVO> roles;
}
