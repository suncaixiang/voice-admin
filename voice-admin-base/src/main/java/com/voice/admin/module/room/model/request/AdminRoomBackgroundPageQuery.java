package com.voice.admin.module.room.model.request;

import com.voice.common.api.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 房间背景图库分页。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "房间背景分页查询")
public class AdminRoomBackgroundPageQuery extends PageParam {
    /** 1 启用，0 停用。空表示不限。 */
    @Schema(description = "1启用 0停用。空表示全部", allowableValues = {"0", "1"})
    private Integer enabled;
}
