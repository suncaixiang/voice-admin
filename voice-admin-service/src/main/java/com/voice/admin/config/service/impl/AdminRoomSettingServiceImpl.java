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
        RoomSetting before = settings.get();
        RoomSetting changes = request.clone(RoomSetting.class);
        settings.update(changes);
        // 省略上麦方式时 SQL 保留原值，审计也按实际生效的值记录。
        String mode = changes.getDefaultSeatMode() == null ? before.getDefaultSeatMode() : changes.getDefaultSeatMode();
        AdminAudit.set("1", summary(before, before.getDefaultSeatMode()), summary(changes, mode));
    }

    /** 只记录可编辑的五个业务值，封面使用对象键以免缓存地址进入日志。 */
    private static String summary(RoomSetting row, String mode) {
        return "封面=" + row.getDefaultRoomCoverKey() + " 管理员上限=" + row.getAdminLimit()
                + " 上麦方式=" + mode + " 排麦模式=" + row.getDefaultQueueMode() + " 麦位数=" + row.getDefaultSeatCount();
    }
}
