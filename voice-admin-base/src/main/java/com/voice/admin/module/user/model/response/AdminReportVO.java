package com.voice.admin.module.user.model.response;

import lombok.Data;
import lombok.ToString;
import java.time.LocalDateTime;

/**
 * 运营举报列表，只包含表格所需的摘要。
 *
 * @author scx
 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class AdminReportVO {
    /** 举报编号。 */
    private String id;
    /** 举报人用户号。 */
    private String reporterUserId;
    /** 被举报用户号，房间举报为空。 */
    private String targetUserId;
    /** 举报入口。 */
    private String source;
    /** 对象业务编号，消息举报为空。 */
    private String targetId;
    /** 举报原因。 */
    private String reasonType;
    /** 补充说明。 */
    private String details;
    /** 当前处理状态。 */
    private String status;
    /** 处理人员主键。 */
    private Long handlerId;
    /** 处理时间，UTC+3。 */
    private LocalDateTime handledAt;
    /** 提交时间，UTC+3。 */
    private LocalDateTime created;
    /** 入口名称。 */
    private String sourceName;
    /** 举报对象类型。 */
    private String targetType;
    /** 举报对象类型名称。 */
    private String targetTypeName;
    /** 举报原因名称。 */
    private String reasonName;
    /** 处理状态名称。 */
    private String statusName;
}
