package com.voice.admin.module.config.model.request;

import com.voice.common.api.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Banner 分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Banner 分页查询")
public class AdminBannerPageQuery extends PageParam {
    /** HOME 首页，DISCOVER 发现页。空表示不限。 */
    @Schema(description = "HOME首页，DISCOVER发现页。空表示全部", allowableValues = {"HOME", "DISCOVER"})
    private String placement;
    /** 1 启用，0 停用。空表示不限。 */
    @Schema(description = "1启用 0停用", allowableValues = {"0", "1"})
    private Integer enabled;
}
