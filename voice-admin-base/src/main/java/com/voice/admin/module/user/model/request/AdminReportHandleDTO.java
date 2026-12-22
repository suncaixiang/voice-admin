package com.voice.admin.module.user.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 客服完成举报处理，只需举报编号和可选的内部备注。
 *
 * @author scx
 */
public record AdminReportHandleDTO(
        /** 举报记录编号。 */
        @NotNull @Positive Long id,
        /** 仅客服可见的处理备注。 */
        String remark) {
}
