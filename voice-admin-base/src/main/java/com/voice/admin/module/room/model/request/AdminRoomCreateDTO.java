package com.voice.admin.module.room.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台代建房间。封面、背景和简介可空。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "代建房间")
public class AdminRoomCreateDTO extends AbstractObject {
    /** 房主 8 位用户号。 */
    @NotBlank
    @Schema(description = "房主8位用户号", example = "37261948", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ownerUserId;
    /** 房间名称。 */
    @NotBlank
    @Schema(description = "房间名称。4到30个字符", example = "Night Talk", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roomName;
    /** 封面对象键。 */
    @Schema(description = "封面对象键。可空。须是 scene=ROOM_COVER 已上传、尚未审核的图")
    private String coverKey;
    /** 背景图对象键。 */
    @Schema(description = "背景图对象键。从图库启用项里选。可空")
    private String backgroundKey;
    /** 简介。 */
    @Schema(description = "简介。可空，最多200个字符")
    private String introduction;
}
