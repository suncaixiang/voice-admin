package com.voice.admin.module.system.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 一组主键。分配角色或菜单时按整组替换。
 *
 * @author scx
 */
@Data
@Schema(description = "一组主键")
public class AdminIdsDTO {
    /** 角色或菜单主键。 */
    @Schema(description = "角色或菜单主键")
    private List<Long> ids;
}
