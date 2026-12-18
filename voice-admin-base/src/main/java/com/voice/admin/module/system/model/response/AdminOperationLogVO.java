package com.voice.admin.module.system.model.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台操作日志。
 *
 * @author scx
 */
@Data
public class AdminOperationLogVO {
    /** 日志主键。 */
    private Long id;
    /** 操作人账号主键。 */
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
}
