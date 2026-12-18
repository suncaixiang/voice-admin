package com.voice.admin.config.service.impl;

import com.voice.admin.config.service.AdminBannerService;
import com.voice.admin.module.config.model.request.AdminBannerPageQuery;
import com.voice.admin.module.config.model.request.AdminBannerSaveDTO;
import com.voice.admin.module.config.model.response.AdminBannerVO;
import com.voice.admin.support.AdminAudit;
import com.voice.common.api.OffsetPage;
import com.voice.common.bean.ObjectUtils;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.config.dataobject.BannerDO;
import com.voice.config.model.BannerQuery;
import com.voice.config.model.command.BannerCommand;
import com.voice.config.service.BannerService;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.service.MediaResourceService;
import com.voice.user.util.AdminImages;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台 Banner。规则在 Core，这里确认图片已经上传，并拼出展示地址。
 *
 * @author scx
 */
@Service
public class AdminBannerServiceImpl implements AdminBannerService {
    /** Banner 规则。 */
    @Resource
    private BannerService banners;
    /** 图片必须是已经上传的运营后台对象。 */
    @Resource
    private MediaResourceService resources;
    /** 列表和详情用对象键拼公开地址，库里不存地址。 */
    @Resource
    private MediaStorageService storage;

    @Override
    public OffsetPage<AdminBannerVO> page(AdminBannerPageQuery query) {
        BannerQuery condition = query.clone(BannerQuery.class);
        OffsetPage<BannerDO> result = banners.page(condition);
        List<AdminBannerVO> items = ObjectUtils.convertList(result.items(), AdminBannerVO.class);
        // 库里只存对象键。列表要展示，公开地址在这里现拼，不回写。
        items.forEach(this::fill);
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    @Override
    public AdminBannerVO get(long id) {
        AdminBannerVO item = banners.get(id).clone(AdminBannerVO.class);
        fill(item);
        return item;
    }

    @Override
    public long create(AdminBannerSaveDTO request) {
        BannerCommand command = request.clone(BannerCommand.class);
        command.setImageKey(imageKey(request.getImageKey(), true));
        long id = banners.create(command);
        AdminAudit.set(String.valueOf(id), "", text(request));
        return id;
    }

    @Override
    public void update(long id, AdminBannerSaveDTO request) {
        BannerDO before = banners.get(id);
        BannerCommand command = request.clone(BannerCommand.class);
        command.setImageKey(imageKey(request.getImageKey(), false));
        banners.update(id, command);
        AdminAudit.set(String.valueOf(id), text(before), text(request));
    }

    /**
     * 新增必须带已上传的 Banner 图。修改不传对象键时留给 Core 保留原来的键。
     */
    private String imageKey(String imageKey, boolean required) {
        if (imageKey == null || imageKey.isBlank()) {
            // 新增没有图不能落库。修改不传键时返回空，交给 Core 保留原来的图。
            if (required) {
                throw new BizException(ErrorCode.BAD_REQUEST, "请上传 Banner 图");
            }
            return null;
        }
        // 只接受本后台已经上传的运营图，避免把用户私有对象或未登记的键挂到 Banner。
        return AdminImages.requireUploaded(resources, imageKey.strip(), "Banner 图片不正确");
    }

    /**
     * 公开地址只放在响应里，库里不存地址。
     */
    private void fill(AdminBannerVO item) {
        item.setImageUrl(storage.publicUrl(item.getImageKey()));
    }

    /**
     * 操作日志里记下位置和标题。
     */
    private static String text(BannerDO row) {
        return row.getPlacement() + " " + row.getTitle();
    }

    /**
     * 操作日志里记下这次提交的位置和标题。
     */
    private static String text(AdminBannerSaveDTO request) {
        return request.getPlacement() + " " + request.getTitle();
    }
}
