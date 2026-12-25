package com.voice.admin.module.room.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 运营后台按房间和审核状态查询解散申请。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "房间解散申请分页查询")
public class AdminRoomDissolvePageQuery extends PageParam {
    /** 七位房间号，空表示全部。 */
    @Pattern(regexp = "|[0-9]{7}", message = "房间号必须为七位数字")
    private String roomNo;
    /** 审核状态，空表示全部。 */
    @Schema(allowableValues = {"PENDING", "APPROVED", "REJECTED", "AUTO_APPROVED", "ADMIN_DISSOLVED", "OWNER_CANCELLED"})
    private String reviewStatus;
}
