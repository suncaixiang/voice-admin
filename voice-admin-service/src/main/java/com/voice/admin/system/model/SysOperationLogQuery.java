package com.voice.admin.system.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志筛选条件。页码由 MyBatis-Plus 的 Page 携带。
 *
 * @author scx
 */
@Data
public class SysOperationLogQuery {
    /** 操作人账号，模糊匹配。 */
    private String username;
    /** 模块。 */
    private String module;
    /** 结果。 */
    private String result;
    /** 开始时间，含。 */
    private LocalDateTime from;
    /** 结束时间，不含。 */
    private LocalDateTime to;
}
