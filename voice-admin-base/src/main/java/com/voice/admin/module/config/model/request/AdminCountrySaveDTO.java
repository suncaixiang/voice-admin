package com.voice.admin.module.config.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 新增或修改国家。旗帜先走图片上传，这里提交对象键。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "保存国家")
public class AdminCountrySaveDTO extends AbstractObject {
    /** 国家/地区名称。 */
    @NotBlank
    @Size(max = 64)
    @Schema(description = "国家/地区名称", example = "沙特阿拉伯")
    private String name;
    /** 二位代码。 */
    @NotBlank
    @Pattern(regexp = "[A-Za-z]{2}")
    @Schema(description = "二位代码", example = "SA")
    private String alpha2;
    /** 三位代码。 */
    @NotBlank
    @Pattern(regexp = "[A-Za-z]{3}")
    @Schema(description = "三位代码", example = "SAU")
    private String alpha3;
    /** 数字代码，保留前导零。 */
    @NotBlank
    @Pattern(regexp = "\\d{3}")
    @Schema(description = "数字代码，保留前导零", example = "682")
    private String numericCode;
    /** 电话区号，1 到 4 位数字，不含加号。 */
    @NotBlank
    @Pattern(regexp = "\\d{1,4}")
    @Schema(description = "电话区号，不含加号", example = "966")
    private String dialCode;
    /** 旗帜对象键。使用上传接口 scene=ADMIN 返回的 objectKey。新增必填，修改不传则保留原图。 */
    @Size(max = 128)
    @Schema(description = "旗帜对象键。上传接口 scene 取 ADMIN。新增必填，修改不传则保留原图", example = "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png")
    private String flagKey;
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
