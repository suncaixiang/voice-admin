package com.voice.admin.system.dataobject;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.voice.common.bean.AbstractObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 菜单和操作权限，对应 voice_admin.sys_menu。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_menu")
public class SysMenuDO extends AbstractObject {
    /** 主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 父级菜单，0 为根。 */
    private Long parentId;
    /** 菜单名称。 */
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
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String permissionCode;
    /** 排序，小的在前。 */
    private Integer sort;
    /** 1 显示，0 隐藏。隐藏仍可能有权限。 */
    private Integer visible;
    /** ENABLED 启用，DISABLED 停用。停用后不计入账号权限。 */
    private String status;
    /** 备注。 */
    private String remark;
    /** 创建人，sys_user.id。 */
    private Long createdBy;
    /** 更新人，sys_user.id。 */
    private Long updatedBy;
    /** 创建时间，UTC+3，由数据库默认值写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime created;
    /** 更新时间，UTC+3，由数据库在更新时写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime modified;
    /** 0 未删除，删除后写成该行 id。 */
    private Long deleted;
}
