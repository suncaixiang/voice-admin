package com.voice.admin.module.system.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 菜单或按钮。
 *
 * @author scx
 */
@Data
@Schema(description = "菜单或按钮")
public class AdminMenuVO {
    /** 菜单主键。 */
    private Long id;
    /** 父级菜单，0 为根。 */
    private Long parentId;
    /** 名称。 */
    private String menuName;
    /** DIRECTORY 目录，MENU 页面，BUTTON 操作。 */
    private String menuType;
    /** 路由名称。 */
    private String routeName;
    /** 路由地址。 */
    private String routePath;
    /** 前端组件路径。 */
    private String component;
    /** 菜单图标。 */
    private String icon;
    /** 权限标识。目录可空，按钮必填。 */
    private String permissionCode;
    /** 排序，小的在前。 */
    private Integer sort;
    /** 1 显示，0 隐藏。 */
    private Integer visible;
    /** ENABLED 启用，DISABLED 停用。 */
    private String status;
    /** 备注。 */
    private String remark;
    /** 子菜单。 */
    private List<AdminMenuVO> children;
}
