package com.voice.admin.config.service.impl;

import com.voice.admin.config.service.AdminMediaReviewService;
import com.voice.admin.module.config.model.request.AdminMediaReviewDecision;
import com.voice.admin.module.config.model.response.AdminMediaReviewVO;
import com.voice.admin.support.AdminContext;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageParam;
import com.voice.common.bean.ObjectUtils;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.service.MediaReviewService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台图片人工复审。规则在 Core，这里补上预览地址和当前审核人。
 *
 * @author scx
 */
@Service
public class AdminMediaReviewServiceImpl implements AdminMediaReviewService {
    /** 审核规则。 */
    @Resource
    private MediaReviewService reviews;
    /** 用对象键拼公开地址，只给后台预览。 */
    @Resource
    private MediaStorageService storage;

    /**
     * 查询机器初审已通过、还在等人工复审的图片。
     */
    @Override
    public OffsetPage<AdminMediaReviewVO> page(PageParam query) {
        var result = reviews.pending(query.getPage(), query.getSize());
        List<AdminMediaReviewVO> items = ObjectUtils.convertList(result.items(), AdminMediaReviewVO.class);
        for (AdminMediaReviewVO item : items) {
            // 审核员要看图。地址只放在这次响应里，不写回审核记录。
            item.setUrl(storage.publicUrl(item.getObjectKey()));
        }
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /**
     * 批量审核。同一批在 voice 库里一起提交，结论相同。
     */
    @Override
    public void decide(AdminMediaReviewDecision request) {
        long reviewer = AdminContext.require().userId();
        boolean passed = Boolean.TRUE.equals(request.getPassed());
        try {
            reviews.decide(request.getIds(), passed, reviewer, request.getMessage());
        } catch (org.springframework.dao.ConcurrencyFailureException ex) {
            // Core 代理已回滚整批。仅 MySQL 选为死锁牺牲者时重试一次，不重试业务冲突和超时。
            if (!(ex.getMostSpecificCause() instanceof java.sql.SQLException sql) || sql.getErrorCode() != 1213) {
                throw ex;
            }
            reviews.decide(request.getIds(), passed, reviewer, request.getMessage());
        }
    }
}
