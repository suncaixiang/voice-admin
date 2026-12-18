package com.voice.admin.user.service.impl;

import com.voice.common.bean.ObjectUtils;
import com.voice.admin.module.user.model.request.AdminMomentPageQuery;
import com.voice.admin.module.user.model.response.AdminMomentCommentVO;
import com.voice.admin.module.user.model.response.AdminMomentImageVO;
import com.voice.admin.module.user.model.response.AdminMomentVO;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminContext;
import com.voice.admin.user.service.AdminMomentService;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageParam;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.model.AdminMomentCommentView;
import com.voice.user.model.AdminMomentQuery;
import com.voice.user.model.AdminMomentView;
import com.voice.user.model.MomentImageView;
import com.voice.user.service.MomentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 后台动态。规则在 Core，这里补上预览地址和操作日志。
 *
 * @author scx
 */
@Service
public class AdminMomentServiceImpl implements AdminMomentService {
    /** 动态规则。 */
    @Resource
    private MomentService moments;
    /** 对象键拼公开地址。 */
    @Resource
    private MediaStorageService storage;

    /**
     * 含已删除。图片拒绝位已换成默认动态图。
     */
    @Override
    public OffsetPage<AdminMomentVO> page(AdminMomentPageQuery query) {
        // PageParam 统一提供复制能力，同时保留页码和业务筛选。
        AdminMomentQuery condition = query.clone(AdminMomentQuery.class);
        // 筛选交给 Core。公开地址在组装时按对象键现拼，不从客户端动态视图裁。
        OffsetPage<AdminMomentView> result = moments.adminPage(condition);
        List<AdminMomentVO> items = new ArrayList<>(result.items().size());
        for (AdminMomentView item : result.items()) {
            items.add(view(item));
        }
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /**
     * 运营直接软删。同一条在 voice 库里提交。
     */
    @Override
    @Transactional(transactionManager = "userTransactionManager")
    public void delete(long id) {
        // 删除人写在业务行上，操作日志另记一份，两边都保留。
        moments.deleteByAdmin(id, AdminContext.require().userId());
        AdminAudit.set(String.valueOf(id), "", "删除动态");
    }

    /**
     * 可含已删除评论和删除人。
     */
    @Override
    public OffsetPage<AdminMomentCommentVO> comments(long momentId, PageParam query) {
        // 评论页可以含已删除。删除人在组装时保留，方便核对是谁删的。
        OffsetPage<AdminMomentCommentView> result = moments.adminComments(momentId, query.getPage(), query.getSize());
        List<AdminMomentCommentVO> items = ObjectUtils.convertList(result.items(), AdminMomentCommentVO.class);
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    /**
     * 运营软删评论。删一级评论时一并软删其下回复。
     */
    @Override
    @Transactional(transactionManager = "userTransactionManager")
    public void deleteComment(long commentId) {
        moments.deleteCommentByAdmin(commentId, AdminContext.require().userId());
        AdminAudit.set(String.valueOf(commentId), "", "删除评论");
    }

    /**
     * 只映射运营字段。不从客户端动态视图裁剪。
     */
    private AdminMomentVO view(AdminMomentView item) {
        AdminMomentVO view = item.clone(AdminMomentVO.class);
        // 泛型擦除后两个图片列表都是 List，必须逐项转成后台模型并补公开地址。
        view.setImages(imageViews(item.getImages()));
        return view;
    }

    /**
     * 拒绝位已经是默认动态图对象键。
     */
    private List<AdminMomentImageVO> imageViews(List<MomentImageView> images) {
        // 纯文字动态没有图片。返回空列表，前端不用把 null 当成没加载完。
        if (images == null || images.isEmpty()) {
            return List.of();
        }
        List<AdminMomentImageVO> items = new ArrayList<>(images.size());
        for (MomentImageView image : images) {
            AdminMomentImageVO item = image.clone(AdminMomentImageVO.class);
            item.setUrl(storage.publicUrl(image.getObjectKey()));
            items.add(item);
        }
        return items;
    }
}
