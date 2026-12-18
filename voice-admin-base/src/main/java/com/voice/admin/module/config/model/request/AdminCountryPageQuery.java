package com.voice.admin.module.config.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 国家分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "国家分页查询")
public class AdminCountryPageQuery extends PageParam {
    /** 名称，模糊匹配。 */
    @Schema(description = "国家/地区名称")
    private String name;
    /** 二位代码。 */
    @Schema(description = "二位代码", example = "SA")
    private String alpha2;
    /** 电话区号，不含加号。 */
    @Schema(description = "电话区号，不含加号", example = "966")
    private String dialCode;
    /** 1 启用，0 停用。空表示不限。 */
    @Schema(description = "1启用 0停用", allowableValues = {"0", "1"})
    private Integer enabled;
}
