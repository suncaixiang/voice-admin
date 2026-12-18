package com.voice.admin.user.service.impl;

import com.voice.admin.module.user.model.request.AdminFeedbackPageQuery;
import com.voice.admin.module.user.model.response.AdminFeedbackIssueTypeVO;
import com.voice.admin.module.user.model.response.AdminFeedbackVO;
import com.voice.admin.user.service.AdminFeedbackService;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.enums.FeedbackIssueType;
import com.voice.user.model.AdminFeedbackQuery;
import com.voice.user.model.AdminFeedbackView;
import com.voice.user.service.UserFeedbackService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 将反馈和有序附件转换为运营后台的列表展示数据。
 *
 * @author scx
 */
@Service
public class AdminFeedbackServiceImpl implements AdminFeedbackService {
    /** 已提交的反馈记录。 */
    @Resource
    private UserFeedbackService feedback;
    /** 使用统一的媒体地址转换规则。 */
    @Resource
    private MediaStorageService storage;

    @Override
    public OffsetPage<AdminFeedbackVO> page(AdminFeedbackPageQuery query) {
        var result = feedback.page(query.clone(AdminFeedbackQuery.class));
        var items = result.items().stream().map(this::view).toList();
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /** 对外只返回按提交顺序排列的媒体地址。 */
    private AdminFeedbackVO view(AdminFeedbackView row) {
        var item = row.clone(AdminFeedbackVO.class);
        // 图片和视频共用地址转换，域名未配置时不向列表写入空值。
        item.setUrlList(row.getObjectKeys().stream().map(storage::publicUrl).filter(Objects::nonNull).toList());
        return item;
    }

    /** 返回运营筛选使用的中文选项。 */
    @Override
    public List<AdminFeedbackIssueTypeVO> issueTypes() {
        return Arrays.stream(FeedbackIssueType.values())
                .map(type -> new AdminFeedbackIssueTypeVO(type.name(), type.getAdminLabel()))
                .toList();
    }
}
