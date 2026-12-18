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
 * 后台操作日志，对应 voice_admin.sys_operation_log。只追加。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_operation_log")
public class SysOperationLogDO extends AbstractObject {
    /** 主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 操作人，sys_user.id。 */
    private Long operatorId;
    /** 操作账号。 */
    private String operatorUsername;
    /** 操作模块。 */
    private String module;
    /** CREATE、UPDATE、DELETE。 */
    private String operationType;
    /** 操作描述。 */
    private String description;
    /** 操作对象 ID。 */
    private String targetId;
    /** 请求方法。 */
    private String httpMethod;
    /** 请求地址。 */
    private String requestUri;
    /** 请求 ID。 */
    private String requestId;
    /** 修改前数据。敏感字段已脱敏。 */
    private String beforeData;
    /** 修改后数据。敏感字段已脱敏。 */
    private String afterData;
    /** 操作 IP。 */
    private String clientIp;
    /** SUCCESS 成功，FAILURE 失败。 */
    private String result;
    /** 失败原因。 */
    private String failureReason;
    /** 执行耗时，毫秒。 */
    private Integer elapsedMillis;
    /** 操作时间。 */
    private LocalDateTime operatedAt;
    /** 创建时间，UTC+3，由数据库默认值写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime created;
    /** 更新时间，UTC+3，由数据库在更新时写入。 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime modified;
}
