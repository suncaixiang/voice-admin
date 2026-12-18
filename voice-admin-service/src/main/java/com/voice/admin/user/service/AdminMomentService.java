package com.voice.admin.user.service;

import com.voice.admin.module.user.model.request.AdminMomentPageQuery;
import com.voice.admin.module.user.model.response.AdminMomentCommentVO;
import com.voice.admin.module.user.model.response.AdminMomentVO;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageParam;

/**
 * 后台动态列表、删帖和删评。规则在 Core。
 *
 * @author scx
 */
public interface AdminMomentService {
    /**
     * 分页查询动态。含已删除。
     *
     * @param query 用户号、状态和页码
     * @return 当前页
     */
    OffsetPage<AdminMomentVO> page(AdminMomentPageQuery query);

    /**
     * 运营软删动态。
     *
     * @param id 动态主键
     */
    void delete(long id);

    /**
     * 该动态的评论，可含已删除。
     *
     * @param momentId 动态主键
     * @param query    页码
     * @return 当前页
     */
    OffsetPage<AdminMomentCommentVO> comments(long momentId, PageParam query);

    /**
     * 运营软删评论。删一级评论时一并软删其下回复。
     *
     * @param commentId 评论主键
     */
    void deleteComment(long commentId);
}
