package com.voice.admin.config.service;

import com.voice.admin.module.config.model.request.AdminUserSettingSaveDTO;
import com.voice.admin.module.config.model.response.AdminUserSettingVO;

/**
 * 后台用户设置。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
public interface AdminUserSettingService {
    /**
     * 读取唯一的一行用户设置。
     *
     * @return 用户设置
     */
    AdminUserSettingVO get();

    /**
     * 全量修改注册、关注、好友上限和各场景的默认图。
     *
     * @param request 四项上限和五个已上传的运营图片对象键，全部必填
     */
    void update(AdminUserSettingSaveDTO request);
}
