package com.voice.admin.module.system.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 新建或编辑菜单资源。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "新建或编辑菜单资源")
public class AdminMenuSaveDTO extends AbstractObject {
    /** 父级菜单，0 为根。 */
    @Schema(description = "父级菜单，0 为根")
    private Long parentId;
    /** 名称。 */
    @NotBlank
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String menuName;
    /** DIRECTORY 目录，MENU 页面，BUTTON 操作。 */
    @NotBlank
    @Schema(description = "DIRECTORY、MENU 或 BUTTON", requiredMode = Schema.RequiredMode.REQUIRED)
    private String menuType;
    /** 路由名称。 */
    private String routeName;
    /** 路由地址。 */
    private String routePath;
    /** 前端组件路径。 */
    private String component;
    /** 菜单图标。 */
    private String icon;
    /** 权限标识。按钮必填。 */
    @Schema(description = "权限标识。按钮必填")
    private String permissionCode;
    /** 排序，小的在前。 */
    private Integer sort;
    /** 1 显示，0 隐藏。 */
    @Schema(description = "1 显示，0 隐藏")
    private Integer visible;
    /** ENABLED 启用，DISABLED 停用。 */
    @Schema(description = "ENABLED 或 DISABLED")
    private String status;
    /** 备注。 */
    private String remark;
}
