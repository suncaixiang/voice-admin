package com.voice.admin.module.system.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新建或编辑后台账号。编辑时忽略密码。
 *
 * @author scx
 */
@Data
@Schema(description = "新建或编辑后台账号。编辑时忽略密码")
public class AdminUserSaveDTO {
    /** 登录账号，4 到 64 位字母、数字或下划线。仅新建时使用。 */
    @Schema(description = "登录账号，4到64位字母、数字或下划线")
    private String username;
    /** 初始密码，8 到 64 位。仅新建时使用。 */
    @Schema(description = "初始密码，8到64位。仅新建时使用")
    private String password;
    /** 姓名。 */
    @NotBlank
    @Size(max = 64)
    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String displayName;
    /** 备注。 */
    @Size(max = 255)
    @Schema(description = "备注")
    private String remark;
}
