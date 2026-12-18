package com.voice.admin.system.dataobject;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色和菜单权限的关联，对应 voice_admin.sys_role_menu。整组替换，不做逻辑删除。
 *
 * @author scx
 */
@Data
@TableName("sys_role_menu")
public class SysRoleMenuDO {
    /** 主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 角色，sys_role.id。 */
    private Long roleId;
    /** 菜单，sys_menu.id。 */
    private Long menuId;
    /** 创建时间，UTC+3，由数据库默认值写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime created;
    /** 更新时间，UTC+3，由数据库在更新时写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime modified;
}
