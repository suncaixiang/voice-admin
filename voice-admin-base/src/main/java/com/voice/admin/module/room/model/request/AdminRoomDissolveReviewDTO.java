package com.voice.admin.module.room.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * 运营审核房主的解散申请，审核人从登录上下文获取。
 *
 * @author scx
 */
@Schema(description = "审核房间解散申请")
public record AdminRoomDissolveReviewDTO(
        /** 申请编号，回传列表中的字符串。 */
        @NotNull @Positive Long id,
        /** 人工审核仅允许通过或拒绝。 */
        @Schema(allowableValues = {"APPROVED", "REJECTED"})
        @NotBlank String reviewStatus,
        /** 审核备注，仅后台可见。 */
        @Size(max = 500) String reviewRemark) {
}
