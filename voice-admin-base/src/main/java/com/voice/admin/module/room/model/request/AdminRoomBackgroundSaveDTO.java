package com.voice.admin.module.room.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 新增或修改房间背景。图片先走上传，这里提交对象键。不提供删除。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "保存房间背景")
public class AdminRoomBackgroundSaveDTO extends AbstractObject {
    /** 名称。 */
    @NotBlank
    @Size(max = 64)
    @Schema(description = "后台辨认用，客户端可展示。最长 64", example = "Night")
    private String name;
    /** 运营图对象键。新增必填，修改不传则保留原图。 */
    @Size(max = 128)
    @Schema(description = "运营图对象键。上传接口 scene 取 ADMIN。新增必填，修改不传则保留原图",
            example = "admin/20261215/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.jpg")
    private String objectKey;
    /** 1 启用，0 停用。 */
    @NotNull
    @Min(0)
    @Max(1)
    @Schema(description = "1启用 0停用", example = "1")
    private Integer enabled;
    /** 排序，小的在前。 */
    @NotNull
    @Schema(description = "排序，小的在前", example = "0")
    private Integer sort;
}
