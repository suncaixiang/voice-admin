package com.voice.admin.module.system.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 重置密码。
 *
 * @author scx
 */
@Data
@Schema(description = "重置密码")
public class AdminResetPasswordDTO {
    /** 新密码，8 到 64 位。 */
    @NotBlank
    @Size(min = 8, max = 64)
    @Schema(description = "新密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
