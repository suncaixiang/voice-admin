package com.voice.admin.user.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.admin.module.user.model.response.AdminReportDetailVO;
import com.voice.admin.module.user.model.response.AdminReportVO;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.enums.ReportMessageType;
import com.voice.user.model.AdminReportView;
import com.voice.user.model.ReportSnapshot;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import java.util.Map;

/**
 * 组装举报摘要和详情，证据和快照中的媒体统一使用 CDN 地址。
 *
 * @author scx
 */
@Component
public class AdminReportAssembler {
    /** 将媒体对象键转换为 CDN 地址。 */
    @Resource
    private MediaStorageService storage;
    /** 保留快照中的对象键及事件来源。 */
    @Resource
    private ObjectMapper json;

    /** 枚举在 HTTP 边界拆成编码和展示名。 */
    public AdminReportVO summary(AdminReportView row) {
        return describe(row, row.clone(AdminReportVO.class));
    }

    /** 重建嵌套证据列表，不能将领域对象直接返回后台。 */
    public AdminReportDetailVO detail(AdminReportView row) {
        var item = describe(row, row.clone(AdminReportDetailVO.class));
        item.setAttachments(row.getAttachments().stream().map(file -> new AdminReportDetailVO.Attachment(
                file.objectKey(), storage.publicUrl(file.objectKey()), file.contentType())).toList());
        item.setContentSnapshot(snapshot(row.getContentSnapshot()));
        return item;
    }

    /** 由入口推导举报对象类型，不依赖额外配置。 */
    private static <T extends AdminReportVO> T describe(AdminReportView row, T item) {
        var source = row.getSource();
        item.setId(row.getId().toString());
        item.setSource(source.name());
        item.setSourceName(source.getLabel());
        item.setTargetType(source.getTargetType().name());
        item.setTargetTypeName(source.getTargetType().getLabel());
        item.setReasonType(row.getReasonType().name());
        item.setReasonName(row.getReasonType().getLabel());
        item.setStatus(row.getStatus().name());
        item.setStatusName(row.getStatus().getLabel());
        return item;
    }

    /** 不查询实时资料，防止举报提交后被修改的内容覆盖原始快照。 */
    private Map<String, Object> snapshot(ReportSnapshot snapshot) {
        Map<String, Object> view = json.convertValue(snapshot, new TypeReference<>() { });
        if (snapshot.getMessageType() == ReportMessageType.IMAGE) {
            view.put("contentUrl", storage.publicUrl(snapshot.getContent()));
        }
        if (snapshot.getImageKeys() != null) {
            view.put("imageUrls", snapshot.getImageKeys().stream().map(storage::publicUrl).toList());
        }
        if (snapshot.getCoverKey() != null) {
            view.put("coverUrl", storage.publicUrl(snapshot.getCoverKey()));
        }
        if (snapshot.getAvatarKey() != null) {
            view.put("avatarUrl", storage.publicUrl(snapshot.getAvatarKey()));
        }
        if (snapshot.getBackgroundKey() != null) {
            view.put("backgroundUrl", storage.publicUrl(snapshot.getBackgroundKey()));
        }
        return view;
    }
}
