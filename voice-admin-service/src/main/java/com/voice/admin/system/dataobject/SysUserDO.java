package com.voice.admin.system.dataobject;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台账号，对应 voice_admin.sys_user。
 *
 * @author scx
 */
@Data
@TableName("sys_user")
public class SysUserDO {
    /** 变更密码或停用时由数据库原子递增，不允许普通资料更新覆盖。 */
    @TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
    private long authVersion;
    /** 权限缓存版本随角色、菜单变更在同一事务内递增。 */
    @TableField(updateStrategy = FieldStrategy.NEVER, insertStrategy = FieldStrategy.NEVER)
    private long permissionVersion;
    /** 主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 登录账号。 */
    private String username;
    /** BCrypt 密码哈希，不存明文。 */
    private String passwordHash;
    /** 姓名。 */
    private String displayName;
    /** ENABLED 启用，DISABLED 停用。 */
    private String status;
    /** 备注。 */
    private String remark;
    /** 最近登录时间。 */
    private LocalDateTime lastLoginAt;
    /** 最近登录 IP。 */
    private String lastLoginIp;
    /** 1 表示重置后必须修改密码。 */
    private Integer mustChangePassword;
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
    /** 0 未删除，删除后写成该行 id，登录账号可以再次使用。 */
    private Long deleted;
}
