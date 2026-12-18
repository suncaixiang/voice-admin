package com.voice.admin.config.service;

import com.voice.admin.module.config.model.request.AdminRoomSettingSaveDTO;
import com.voice.admin.module.config.model.response.AdminRoomSettingVO;

/**
 * 后台房间设置的表单转换、图片预览和修改审计。
 *
 * @author scx
 */
public interface AdminRoomSettingService {
    /** 查询当前房间设置。 */
    AdminRoomSettingVO get();

    /** 修改全局设置，同时记录变更前后的业务值。 */
    void update(AdminRoomSettingSaveDTO request);
}
