package com.voice.admin.config.service;

import com.voice.admin.module.config.model.request.AdminMediaReviewDecision;
import com.voice.admin.module.config.model.response.AdminMediaReviewVO;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageParam;

/**
 * 后台图片人工复审。只处理机器初审已经通过的头像和背景图。
 *
 * @author scx
 */
public interface AdminMediaReviewService {
    /**
     * 分页查询等待人工复审的图片。
     *
     * @param query 页码和每页条数
     * @return 当前页
     */
    OffsetPage<AdminMediaReviewVO> page(PageParam query);

    /**
     * 批量审核。人工结论优先，拒绝时撤回原图并使用默认图。
     *
     * @param request 审核记录、结论和说明
     */
    void decide(AdminMediaReviewDecision request);
}
