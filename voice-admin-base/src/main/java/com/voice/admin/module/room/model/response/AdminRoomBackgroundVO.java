package com.voice.admin.module.room.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 房间背景图库。含停用。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "房间背景")
public class AdminRoomBackgroundVO extends AbstractObject {
    /** 主键。 */
    @Schema(description = "主键")
    private Long id;
    /** 名称。 */
    @Schema(description = "名称")
    private String name;
    /** 运营图对象键。 */
    @Schema(description = "运营图对象键")
    private String objectKey;
    /** 由对象键拼出的公开地址。 */
    @Schema(description = "公开地址，由对象键拼出")
    private String imageUrl;
    /** 1 启用，0 停用。 */
    @Schema(description = "1启用 0停用")
    private Integer enabled;
    /** 排序。 */
    @Schema(description = "排序，小的在前")
    private Integer sort;
    /** 创建时间。 */
    @Schema(description = "创建时间")
    private LocalDateTime created;
    /** 更新时间。 */
    @Schema(description = "更新时间")
    private LocalDateTime modified;
}
