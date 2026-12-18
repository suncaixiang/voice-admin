package com.voice.admin.module.system.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 启用或停用。
 *
 * @author scx
 */
@Data
@Schema(description = "启用或停用")
public class AdminStatusDTO {
    /** ENABLED 启用，DISABLED 停用。 */
    @NotBlank
    @Schema(description = "ENABLED 或 DISABLED", allowableValues = {"ENABLED", "DISABLED"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;
}
