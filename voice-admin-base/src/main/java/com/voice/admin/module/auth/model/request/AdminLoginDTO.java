package com.voice.admin.module.auth.model.request;

import lombok.EqualsAndHashCode;
import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 后台登录。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "后台登录")
public class AdminLoginDTO extends AbstractObject {
    /** 登录账号。 */
    @NotBlank
    @Schema(description = "登录账号", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;
    /** 密码。只用于校验，不落日志。 */
    @NotBlank
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @lombok.ToString.Exclude
    private String password;
}
