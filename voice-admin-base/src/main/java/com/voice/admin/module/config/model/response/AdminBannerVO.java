package com.voice.admin.module.config.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Banner 配置。列表包含未生效和停用的记录。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "Banner 配置")
public class AdminBannerVO extends AbstractObject {
    /** 主键。 */
    @Schema(description = "主键")
    private Long id;
    /** 位置。 */
    @Schema(description = "HOME首页，DISCOVER发现页")
    private String placement;
    /** 后台标题。 */
    @Schema(description = "后台标题")
    private String title;
    /** Banner 图对象键。 */
    @Schema(description = "Banner 图对象键", example = "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png")
    private String imageKey;
    /** 由对象键拼出的公开地址，只用于展示。 */
    @Schema(description = "Banner 公开地址，由对象键拼出")
    private String imageUrl;
    /** 打开方式。 */
    @Schema(description = "INTERNAL、EMBEDDED_H5 或 EXTERNAL")
    private String jumpType;
    /** 内部页面编码。两种 H5 为空。 */
    @Schema(description = "ROOM 或 PROFILE。两种 H5 为空")
    private String pageCode;
    /** 跳转目标。房间号、8 位用户号或 https 地址。 */
    @Schema(description = "跳转目标。ROOM 为房间号，PROFILE 为 8 位用户号，两种 H5 为 https 地址")
    private String jumpTarget;
    /** 1 启用，0 停用。 */
    @Schema(description = "1启用 0停用")
    private Integer enabled;
    /** 排序。 */
    @Schema(description = "排序，小的在前")
    private Integer sort;
    /** 开始时间。 */
    @Schema(description = "开始时间，GMT+3。空表示不限制")
    private LocalDateTime startAt;
    /** 结束时间。 */
    @Schema(description = "结束时间，GMT+3。空表示不限制")
    private LocalDateTime endAt;
    /** 创建时间。 */
    @Schema(description = "创建时间")
    private LocalDateTime created;
    /** 更新时间。 */
    @Schema(description = "更新时间")
    private LocalDateTime modified;
}
