package com.voice.admin.module.user.model.response;

/**
 * 运营筛选使用的举报原因选项。
 *
 * @author scx
 */
public record AdminReportReasonTypeVO(
        /** 原因编码。 */
        String reasonType,
        /** 中文名称。 */
        String label) {
}
