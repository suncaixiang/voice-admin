package com.voice.admin.system.model;

import lombok.EqualsAndHashCode;
import com.voice.common.bean.AbstractObject;
import lombok.Data;

/**
 * 写入一条操作日志。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AdminOperationLogCommand extends AbstractObject {
    /** 操作人账号主键。 */
    private Long operatorId;
    /** 操作账号。 */
    private String username;
    /** 操作模块。 */
    private String module;
    /** CREATE、UPDATE、DELETE。 */
    private String type;
    /** 操作描述。 */
    private String description;
    /** 操作对象 ID。 */
    private String targetId;
    /** 请求方法。 */
    private String httpMethod;
    /** 请求地址。 */
    private String uri;
    /** 请求 ID。 */
    private String requestId;
    /** 修改前数据。 */
    private String beforeData;
    /** 修改后数据。 */
    private String afterData;
    /** 操作 IP。 */
    private String ip;
    /** SUCCESS 成功，FAILURE 失败。 */
    private String result;
    /** 失败原因。 */
    private String failureReason;
    /** 执行耗时，毫秒。 */
    private Integer elapsedMillis;
}
