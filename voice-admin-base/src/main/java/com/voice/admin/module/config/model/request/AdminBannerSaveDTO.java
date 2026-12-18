package com.voice.admin.module.config.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 新增或修改 Banner。图片先走上传，这里提交对象键。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "保存 Banner")
public class AdminBannerSaveDTO extends AbstractObject {
    /** 位置。 */
    @NotBlank
    @Size(max = 16)
    @Schema(description = "HOME首页，DISCOVER发现页", example = "HOME", allowableValues = {"HOME", "DISCOVER"})
    private String placement;
    /** 后台列表辨认用的标题。客户端不返回。 */
    @NotBlank
    @Size(max = 64)
    @Schema(description = "后台标题，最长 64。客户端不返回", example = "首页活动")
    private String title;
    /** Banner 图对象键。新增必填，修改不传则保留原图。 */
    @Size(max = 128)
    @Schema(description = "Banner 图对象键。上传接口 scene 取 ADMIN。新增必填，修改不传则保留原图",
            example = "admin/20261208/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png")
    private String imageKey;
    /** 打开方式。 */
    @NotBlank
    @Size(max = 16)
    @Schema(description = "INTERNAL内部页面，EMBEDDED_H5内嵌H5，EXTERNAL外链", example = "INTERNAL",
            allowableValues = {"INTERNAL", "EMBEDDED_H5", "EXTERNAL"})
    private String jumpType;
    /** 内部页面编码。两种 H5 留空。 */
    @Size(max = 16)
    @Schema(description = "内部页面：ROOM房间，PROFILE个人主页。两种 H5 留空", example = "ROOM",
            allowableValues = {"ROOM", "PROFILE"})
    private String pageCode;
    /** 房间号、8 位用户号或 https 地址。修改不传则保留原目标。 */
    @Size(max = 512)
    @Schema(description = "房间号、8位用户号或 https 地址。修改不传则保留原来的目标", example = "1001")
    private String jumpTarget;
    /** 1 启用，0 停用。 */
    @NotNull
    @Min(0)
    @Max(1)
    @Schema(description = "1启用 0停用", example = "1")
    private Integer enabled;
    /** 排序，小的在前。 */
    @NotNull
    @Schema(description = "排序，小的在前", example = "0")
    private Integer sort;
    /** 开始时间，GMT+3。空表示不限制这一端。 */
    @Schema(description = "开始时间，GMT+3。空表示不限制。编辑要保留原值时请再次提交", example = "2026-12-08T00:00:00")
    private LocalDateTime startAt;
    /** 结束时间，GMT+3。空表示不限制这一端。 */
    @Schema(description = "结束时间，GMT+3。空表示不限制。编辑要保留原值时请再次提交", example = "2026-12-31T23:59:59")
    private LocalDateTime endAt;
}
