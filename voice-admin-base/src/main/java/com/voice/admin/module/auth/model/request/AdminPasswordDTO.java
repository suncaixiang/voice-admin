package com.voice.admin.module.auth.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改当前账号密码。
 *
 * @author scx
 */
@Data
@Schema(description = "修改当前账号密码")
public class AdminPasswordDTO {
    /** 原密码。 */
    @NotBlank
    @Schema(description = "原密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String oldPassword;
    /** 新密码，8 到 64 位。 */
    @NotBlank
    @Size(min = 8, max = 64)
    @Schema(description = "新密码，8到64位", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;
}
