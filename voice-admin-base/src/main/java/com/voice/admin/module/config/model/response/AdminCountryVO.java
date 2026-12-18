package com.voice.admin.module.config.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 国家配置。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "国家配置")
public class AdminCountryVO extends AbstractObject {
    /** 主键。 */
    @Schema(description = "主键")
    private Long id;
    /** 国家/地区名称。 */
    @Schema(description = "国家/地区名称")
    private String name;
    /** 二位代码。 */
    @Schema(description = "二位代码")
    private String alpha2;
    /** 三位代码。 */
    @Schema(description = "三位代码")
    private String alpha3;
    /** 数字代码。 */
    @Schema(description = "数字代码")
    private String numericCode;
    /** 电话区号。 */
    @Schema(description = "电话区号，不含加号")
    private String dialCode;
    /** 旗帜对象键。 */
    @Schema(description = "旗帜对象键", example = "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png")
    private String flagKey;
    /** 由对象键拼出的公开地址，只用于展示。 */
    @Schema(description = "旗帜公开地址，由对象键拼出")
    private String flagUrl;
    /** 1 启用，0 停用。 */
    @Schema(description = "1启用 0停用")
    private Integer enabled;
    /** 排序。 */
    @Schema(description = "排序，小的在前")
    private Integer sort;
    /** 创建时间。 */
    @Schema(description = "创建时间")
    private LocalDateTime created;
    /** 更新时间。 */
    @Schema(description = "更新时间")
    private LocalDateTime modified;
}
