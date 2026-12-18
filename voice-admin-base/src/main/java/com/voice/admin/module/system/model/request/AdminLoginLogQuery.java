package com.voice.admin.module.system.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 登录日志分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "登录日志分页查询")
public class AdminLoginLogQuery extends PageParam {
    /** 登录账号。 */
    @Schema(description = "登录账号")
    private String username;
    /** 登录 IP。 */
    @Schema(description = "登录 IP")
    private String loginIp;
    /** SUCCESS 成功，FAILURE 失败。 */
    @Schema(description = "SUCCESS 或 FAILURE")
    private String status;
    /** 开始时间。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "开始时间")
    private LocalDateTime from;
    /** 结束时间。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "结束时间")
    private LocalDateTime to;
}
