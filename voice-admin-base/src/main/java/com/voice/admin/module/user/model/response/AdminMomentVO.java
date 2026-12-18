package com.voice.admin.module.user.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 运营后台看到的一条动态。不含关注、点赞数、评论数和作者头像。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "动态")
public class AdminMomentVO extends AbstractObject {
    /** 动态主键。 */
    @Schema(description = "动态主键")
    private Long id;
    /** 作者 8 位用户号。 */
    @Schema(description = "作者8位用户号")
    private String userId;
    /** 作者昵称。 */
    @Schema(description = "作者昵称")
    private String nickname;
    /** 正文。 */
    @Schema(description = "正文")
    private String content;
    /** 图片。 */
    @Schema(description = "图片")
    private List<AdminMomentImageVO> images;
    /** PENDING、COMPLETED、DELETED。 */
    @Schema(description = "PENDING待审核，COMPLETED审核完成，DELETED已删除")
    private String status;
    /** 删除时间。未删为空。 */
    @Schema(description = "删除时间。未删为空")
    private LocalDateTime deletedAt;
    /** ACCOUNT 作者自删，ADMIN 运营删。未删为空。 */
    @Schema(description = "ACCOUNT作者自删，ADMIN运营删。未删为空")
    private String deletedByType;
    /** 删除人主键。未删为空。 */
    @Schema(description = "ACCOUNT时为8位用户号，ADMIN时为后台账号主键")
    private String deletedById;
    /** 发布时间。 */
    @Schema(description = "发布时间")
    private LocalDateTime created;
}
