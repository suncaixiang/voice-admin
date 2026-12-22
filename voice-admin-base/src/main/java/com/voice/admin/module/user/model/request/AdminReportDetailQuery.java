package com.voice.admin.module.user.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 举报详情查询。
 *
 * @author scx
 */
public record AdminReportDetailQuery(
        /** 举报记录编号。 */
        @NotNull @Positive Long id) {
}
