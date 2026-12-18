package com.voice.admin.module.system.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 后台账号分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "后台账号分页查询")
public class AdminUserPageQuery extends PageParam {
    /** 登录账号，模糊匹配。 */
    @Schema(description = "登录账号")
    private String username;
    /** 姓名，模糊匹配。 */
    @Schema(description = "姓名")
    private String displayName;
    /** ENABLED 启用，DISABLED 停用。 */
    @Schema(description = "ENABLED 或 DISABLED")
    private String status;
    /** 角色主键。 */
    @Schema(description = "角色主键")
    private Long roleId;
    /** 创建时间起。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "创建时间起，例如 2026-12-04T00:00:00")
    private LocalDateTime createdFrom;
    /** 创建时间止。 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Schema(description = "创建时间止，例如 2026-12-04T23:59:59")
    private LocalDateTime createdTo;
}
