package com.voice.admin.module.user.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 运营后台动态分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "动态分页查询")
public class AdminMomentPageQuery extends PageParam {
    /** 8 位用户号。空表示不限。 */
    @Schema(description = "8位用户号。空表示全部")
    private String userId;
    /** PENDING、COMPLETED、DELETED。空表示不限。 */
    @Schema(description = "PENDING待审核，COMPLETED审核完成，DELETED已删除。空表示全部",
            allowableValues = {"PENDING", "COMPLETED", "DELETED"})
    private String status;
}
