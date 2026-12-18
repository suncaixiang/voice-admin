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
 * 后台登录日志，对应 voice_admin.sys_login_log。只追加。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_login_log")
public class SysLoginLogDO extends AbstractObject {
    /** 主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 登录成功时的 sys_user.id，失败可空。 */
    private Long userId;
    /** 当时填写的登录账号。 */
    private String username;
    /** 登录 IP。 */
    private String loginIp;
    /** 浏览器。 */
    private String browser;
    /** 操作系统。 */
    private String osName;
    /** SUCCESS 成功，FAILURE 失败。 */
    private String status;
    /** 失败原因。不记录密码和 Token。 */
    private String failureReason;
    /** 登录时间。 */
    private LocalDateTime loginAt;
    /** 创建时间，UTC+3，由数据库默认值写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime created;
    /** 更新时间，UTC+3，由数据库在更新时写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime modified;
}
