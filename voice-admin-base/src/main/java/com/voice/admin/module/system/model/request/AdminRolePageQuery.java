package com.voice.admin.module.system.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台角色分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "后台角色分页查询")
public class AdminRolePageQuery extends PageParam {
    /** 角色名称，模糊匹配。 */
    @Schema(description = "角色名称")
    private String roleName;
    /** 角色编码，模糊匹配。 */
    @Schema(description = "角色编码")
    private String roleCode;
    /** ENABLED 启用，DISABLED 停用。 */
    @Schema(description = "ENABLED 或 DISABLED")
    private String status;
}
