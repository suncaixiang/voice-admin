package com.voice.admin.config.service.impl;

import com.voice.admin.config.service.AdminRoomSettingService;
import com.voice.admin.module.config.model.request.AdminRoomSettingSaveDTO;
import com.voice.admin.module.config.model.response.AdminRoomSettingVO;
import com.voice.admin.support.AdminAudit;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.room.model.RoomSetting;
import com.voice.room.service.RoomSettingService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 后台房间设置。业务约束由房间模块统一校验。
 *
 * @author scx
 */
@Service
public class AdminRoomSettingServiceImpl implements AdminRoomSettingService {
    /** 房间设置业务服务。 */
    @Resource
    private RoomSettingService settings;
    /** 默认图预览地址。 */
    @Resource
    private MediaStorageService storage;

    @Override
    public AdminRoomSettingVO get() {
        var view = settings.get().clone(AdminRoomSettingVO.class);
        // 迁移前未配置封面时返回空值，运营上传后才有预览图。
        view.setDefaultRoomCoverUrl(storage.publicUrl(view.getDefaultRoomCoverKey()));
        return view;
    }

    @Override
    public void update(AdminRoomSettingSaveDTO request) {
        var change = settings.update(request.clone(RoomSetting.class));
        AdminAudit.set("1", summary(change.before()), summary(change.after()));
    }

    /** 只记录可编辑的五个业务值，封面使用对象键以免缓存地址进入日志。 */
    private static String summary(RoomSetting row) {
        return "封面=" + row.getDefaultRoomCoverKey() + " 管理员上限=" + row.getAdminLimit()
                + " 上麦方式=" + row.getDefaultSeatMode() + " 排麦模式=" + row.getDefaultQueueMode() + " 麦位数=" + row.getDefaultSeatCount();
    }
}
