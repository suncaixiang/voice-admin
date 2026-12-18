package com.voice.admin.module.room.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 后台房间。含已解散。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "房间")
public class AdminRoomVO extends AbstractObject {
    /** 7 位房间号。 */
    @Schema(description = "7 位房间号", example = "4829173")
    private String roomNo;
    /** 房主 8 位用户号。 */
    @Schema(description = "房主8位用户号", example = "37261948")
    private String ownerUserId;
    /** 房间名称。 */
    @Schema(description = "房间名称")
    private String roomName;
    /** 封面对象键。 */
    @Schema(description = "封面对象键。未上传时为空")
    private String coverKey;
    /** 封面公开地址。 */
    @Schema(description = "封面公开地址。没有封面时为空")
    private String coverUrl;
    /** 背景图对象键。 */
    @Schema(description = "背景图对象键。未选时为空")
    private String backgroundKey;
    /** 背景图公开地址。 */
    @Schema(description = "背景图公开地址。未选时为空")
    private String backgroundUrl;
    /** 简介。 */
    @Schema(description = "简介")
    private String introduction;
    /** 国家代码。 */
    @Schema(description = "国家 ISO alpha2")
    private String countryCode;
    /** 准入方式。 */
    @Schema(description = "OPEN 或 PASSWORD")
    private String accessType;
    /** 麦位数。 */
    @Schema(description = "麦位数")
    private Integer seatCount;
    /** 自由上麦或排麦。 */
    @Schema(description = "上麦方式", allowableValues = {"FREE", "QUEUE"})
    private String seatMode;
    /** 排麦批准方式。 */
    @Schema(description = "排麦批准方式", allowableValues = {"AUTO", "MANUAL"})
    private String queueMode;
    /** ACTIVE 或 DISSOLVED。 */
    @Schema(description = "ACTIVE正常，DISSOLVED已解散")
    private String status;
    /** 解散时间。 */
    @Schema(description = "解散时间，GMT+3。未解散为空")
    private LocalDateTime dissolvedAt;
    /** 创建时间。 */
    @Schema(description = "创建时间")
    private LocalDateTime created;
    /** 更新时间。 */
    @Schema(description = "更新时间")
    private LocalDateTime modified;
}
