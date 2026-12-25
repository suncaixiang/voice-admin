package com.voice.admin.module.config.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 等待人工复审的图片。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "等待人工复审的图片")
public class AdminMediaReviewVO extends AbstractObject {
    /** 审核记录主键。通过和拒绝时提交这个值。 */
    @Schema(description = "审核记录主键")
    private Long id;
    /** 用户看到的 8 位用户号。 */
    @Schema(description = "8位用户号")
    private String userId;
    /** 场景，AVATAR、BACKGROUND、MOMENT 或 ROOM_COVER。 */
    @Schema(description = "场景", allowableValues = {"AVATAR", "BACKGROUND", "MOMENT", "ROOM_COVER"})
    private String scene;
    /** 动态主键。头像和背景图为空。 */
    @Schema(description = "动态主键。头像和背景图为空")
    private Long momentId;
    /** 待公开的对象键。 */
    @Schema(description = "待公开的对象键")
    private String objectKey;
    /** 待审新图的公开地址。 */
    @Schema(description = "待审新图地址")
    private String url;
    /** 机审结果，包含尚未返回或暂不可用。 */
    private String machineStatus;
    /** 人工审核状态。 */
    private String humanStatus;
    /** 当前生效的展示状态，和人工待审进度独立。 */
    private String effectiveStatus;
    /** 审核记录创建时间。 */
    @Schema(description = "创建时间")
    private LocalDateTime created;
}
