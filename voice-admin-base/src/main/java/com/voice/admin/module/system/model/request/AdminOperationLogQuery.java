package com.voice.admin.module.system.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 操作日志分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "操作日志分页查询")
public class AdminOperationLogQuery extends PageParam {
    /** 操作账号。 */
    @Schema(description = "操作账号")
    private String username;
    /** 操作模块。 */
    @Schema(description = "操作模块")
    private String module;
    /** SUCCESS 成功，FAILURE 失败。 */
    @Schema(description = "SUCCESS 或 FAILURE")
    private String result;
    /** 开始时间。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "开始时间")
    private LocalDateTime from;
    /** 结束时间。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "结束时间")
    private LocalDateTime to;
}
