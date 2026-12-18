package com.voice.admin.module.user.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 运营后台看到的一条评论。不含头像。可含已删除及删除人。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "动态评论")
public class AdminMomentCommentVO extends AbstractObject {
    /** 评论主键。 */
    @Schema(description = "评论主键")
    private Long id;
    /** 动态主键。 */
    @Schema(description = "动态主键")
    private Long momentId;
    /** 评论人 8 位用户号。 */
    @Schema(description = "评论人8位用户号")
    private String userId;
    /** 评论人昵称。 */
    @Schema(description = "评论人昵称")
    private String nickname;
    /** 正文。 */
    @Schema(description = "正文")
    private String content;
    /** 所属一级评论主键。一级评论为空。回复一律挂在一级评论上。 */
    @Schema(description = "所属一级评论主键。一级评论为空。回复一律挂在一级评论上")
    private Long parentId;
    /** 被回复者 8 位用户号。一级评论为空。回复某条回复时仍是那条回复的作者。 */
    @Schema(description = "被回复者8位用户号。一级评论为空。回复某条回复时仍是那条回复的作者")
    private String replyToUserId;
    /** NORMAL、DELETED。 */
    @Schema(description = "NORMAL正常，DELETED已删除")
    private String status;
    /** 删除时间。未删为空。 */
    @Schema(description = "删除时间。未删为空")
    private LocalDateTime deletedAt;
    /** SELF、MOMENT_OWNER、ADMIN。未删为空。 */
    @Schema(description = "SELF本人，MOMENT_OWNER动态作者，ADMIN运营。未删为空")
    private String deleteRole;
    /** 删除人主键。未删为空。 */
    @Schema(description = "SELF和MOMENT_OWNER时为8位用户号，ADMIN时为后台账号主键")
    private String deletedById;
    /** 评论时间。 */
    @Schema(description = "评论时间")
    private LocalDateTime created;
}
