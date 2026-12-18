package com.voice.admin.module.room.model.request;

import com.voice.common.api.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 后台房间分页。含已解散。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "房间分页查询")
public class AdminRoomPageQuery extends PageParam {
    /** 房主 8 位用户号。空表示不限。 */
    @Schema(description = "房主8位用户号。空表示全部")
    private String ownerUserId;
    /** ACTIVE 或 DISSOLVED。空表示不限。 */
    @Schema(description = "ACTIVE正常，DISSOLVED已解散。空表示全部", allowableValues = {"ACTIVE", "DISSOLVED"})
    private String status;
}
