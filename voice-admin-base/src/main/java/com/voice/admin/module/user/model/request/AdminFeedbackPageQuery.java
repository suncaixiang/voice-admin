package com.voice.admin.module.user.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 运营后台用户反馈分页条件。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户反馈筛选")
public class AdminFeedbackPageQuery extends PageParam {
    /** 可选，按问题类型精确匹配。 */
    @Schema(description = "问题类型", allowableValues = {"LOGIN_REGISTRATION", "VOICE_ROOM", "CHAT", "RECHARGE", "SECURITY", "USER_EXPERIENCE", "LAG_CRASH", "SUGGESTIONS"})
    private String issueType;
}
