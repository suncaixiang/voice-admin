package com.voice.admin.system.dataobject;

import lombok.EqualsAndHashCode;
import com.voice.common.bean.AbstractObject;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台角色，对应 voice_admin.sys_role。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_role")
public class SysRoleDO extends AbstractObject {
    /** 批量查询绑定关系时的账号主键，不属于角色表。 */
    @TableField(exist = false)
    private Long boundUserId;
    /** 主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 角色名称。 */
    private String roleName;
    /** 角色编码，如 SUPER_ADMIN。 */
    private String roleCode;
    /** ENABLED 启用，DISABLED 停用。停用后权限不再生效。 */
    private String status;
    /** 排序，小的在前。 */
    private Integer sort;
    /** 备注。 */
    private String remark;
    /** 1 表示受保护的超级管理员角色。列名是 protected。 */
    @TableField("protected")
    private Integer protectedRole;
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
    /** 0 未删除，删除后写成该行 id，角色编码可以再次使用。 */
    private Long deleted;
}
