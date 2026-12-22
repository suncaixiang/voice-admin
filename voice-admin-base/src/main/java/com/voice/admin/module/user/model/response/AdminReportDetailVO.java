package com.voice.admin.module.user.model.response;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.util.Map;
import java.util.List;
import java.time.LocalDateTime;

/**
 * 有查看权限的客服打开详情后才加载的证据和处理备注。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class AdminReportDetailVO extends AdminReportVO {
    /** 提交时保存的快照及媒体地址。 */
    private Map<String, Object> contentSnapshot;
    /** 按用户提交顺序排列的证据。 */
    private List<Attachment> attachments;
    /** 内部处理备注。 */
    private String handleRemark;
    /** 记录更新时间，UTC+3。 */
    private LocalDateTime modified;

    /**
     * 举报证据及对应的媒体地址。
     *
     * @author scx
     */
    public record Attachment(
            /** 证据对象键。 */
            String objectKey,
            /** 文件的 CDN 地址。 */
            String url,
            /** 文件类型。 */
            String contentType) {
    }
}
