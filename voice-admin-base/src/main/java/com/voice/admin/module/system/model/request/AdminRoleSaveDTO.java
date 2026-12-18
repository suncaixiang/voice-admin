package com.voice.admin.module.system.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新建或编辑角色。编辑时不修改角色编码。
 *
 * @author scx
 */
@Data
@Schema(description = "新建或编辑角色。编辑时不修改角色编码")
public class AdminRoleSaveDTO {
    /** 角色名称。 */
    @NotBlank
    @Size(max = 64)
    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;
    /** 角色编码，2 到 64 位大写字母、数字或下划线。仅新建时使用。 */
    @Schema(description = "角色编码，2到64位大写字母、数字或下划线。仅新建时使用")
    private String roleCode;
    /** 排序，小的在前。 */
    @Schema(description = "排序，小的在前")
    private Integer sort;
    /** 备注。 */
    @Size(max = 255)
    @Schema(description = "备注")
    private String remark;
}
