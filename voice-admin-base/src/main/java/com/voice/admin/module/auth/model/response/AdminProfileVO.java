package com.voice.admin.module.auth.model.response;

import com.voice.admin.module.system.model.response.AdminRoleVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 当前后台账号。
 *
 * @author scx
 */
@Data
@Schema(description = "当前后台账号")
public class AdminProfileVO {
    /** 账号主键。 */
    private Long id;
    /** 登录账号。 */
    private String username;
    /** 姓名。 */
    private String displayName;
    /** ENABLED 启用，DISABLED 停用。 */
    private String status;
    /** 为 true 时需要先修改密码。 */
    private Boolean mustChangePassword;
    /** 为 true 时持有启用中的受保护角色。 */
    private Boolean protectedAdmin;
    /** 当前角色。 */
    private List<AdminRoleVO> roles;
}
