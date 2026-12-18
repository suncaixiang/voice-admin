package com.voice.admin.module.system.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台角色。
 *
 * @author scx
 */
@Data
@Schema(description = "后台角色")
public class AdminRoleVO {
    /** 角色主键。 */
    private Long id;
    /** 角色名称。 */
    private String roleName;
    /** 角色编码。 */
    private String roleCode;
    /** ENABLED 启用，DISABLED 停用。 */
    private String status;
    /** 排序，小的在前。 */
    private Integer sort;
    /** 备注。 */
    private String remark;
    /** 为 true 时是受保护的超级管理员角色。 */
    private Boolean protectedRole;
    /** 创建时间，UTC+3。 */
    private LocalDateTime created;
}
