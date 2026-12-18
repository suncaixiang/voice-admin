package com.voice.admin.user.service;

import com.voice.admin.module.user.model.request.AdminFeedbackPageQuery;
import com.voice.admin.module.user.model.response.AdminFeedbackIssueTypeVO;
import com.voice.admin.module.user.model.response.AdminFeedbackVO;
import com.voice.common.api.OffsetPage;

import java.util.List;

/**
 * 运营后台用户反馈查询。
 *
 * @author scx
 */
public interface AdminFeedbackService {
    /** 返回按提交顺序排列的附件及短时预览地址。 */
    OffsetPage<AdminFeedbackVO> page(AdminFeedbackPageQuery query);

    /** 查询运营筛选使用的问题类型。 */
    List<AdminFeedbackIssueTypeVO> issueTypes();
}
