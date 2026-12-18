package com.voice.admin.config.service.impl;

import com.voice.admin.config.service.AdminUserSettingService;
import com.voice.admin.module.config.model.request.AdminUserSettingSaveDTO;
import com.voice.admin.module.config.model.response.AdminUserSettingVO;
import com.voice.admin.support.AdminAudit;
import com.voice.common.text.Texts;
import com.voice.config.dataobject.UserSettingDO;
import com.voice.config.model.command.UserSettingCommand;
import com.voice.config.service.UserSettingService;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.service.MediaResourceService;
import com.voice.user.util.AdminImages;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 后台用户设置。规则在 Core，这里只转换后台的请求和响应。
 *
 * @author scx
 */
@Service
public class AdminUserSettingServiceImpl implements AdminUserSettingService {
    /** 用户设置规则。 */
    @Resource
    private UserSettingService settings;
    /** 默认图必须是已经上传的对象。 */
    @Resource
    private MediaResourceService resources;
    /** 详情用对象键拼公开地址，库里不存地址。 */
    @Resource
    private MediaStorageService storage;

    @Override
    public AdminUserSettingVO get() {
        AdminUserSettingVO view = settings.get().clone(AdminUserSettingVO.class);
        fill(view);
        return view;
    }

    @Override
    public void update(AdminUserSettingSaveDTO request) {
        UserSettingDO before = settings.get();
        UserSettingCommand command = request.clone(UserSettingCommand.class);
        // 全量更新只接受本次提交的对象键，旧设置仅用于审计，不能替缺失字段补值。
        command.setDefaultBackgroundKey(imageKey(request.getDefaultBackgroundKey(), "默认背景图不正确"));
        command.setDefaultMomentKey(imageKey(request.getDefaultMomentKey(), "默认动态图不正确"));
        command.setDefaultAvatarMaleKey(imageKey(request.getDefaultAvatarMaleKey(), "男生默认头像不正确"));
        command.setDefaultAvatarFemaleKey(imageKey(request.getDefaultAvatarFemaleKey(), "女生默认头像不正确"));
        command.setDefaultAvatarUndisclosedKey(imageKey(request.getDefaultAvatarUndisclosedKey(), "不愿透露的默认头像不正确"));
        settings.update(command);
        AdminAudit.set("1", text(before), text(command));
    }

    /** 校验默认图属于运营上传场景且已登记，拒绝空值和图片地址。 */
    private String imageKey(String requested, String message) {
        // 去掉首尾空白，再按完整对象键核对资源，不能只校验 ADMIN 前缀。
        return AdminImages.requireUploaded(resources, Texts.blankToNull(requested), message);
    }

    /**
     * 公开地址只放在响应里，方便页面直接展示。
     */
    private void fill(AdminUserSettingVO view) {
        view.setDefaultBackgroundUrl(storage.publicUrl(view.getDefaultBackgroundKey()));
        view.setDefaultMomentUrl(storage.publicUrl(view.getDefaultMomentKey()));
        view.setDefaultAvatarMaleUrl(storage.publicUrl(view.getDefaultAvatarMaleKey()));
        view.setDefaultAvatarFemaleUrl(storage.publicUrl(view.getDefaultAvatarFemaleKey()));
        view.setDefaultAvatarUndisclosedUrl(storage.publicUrl(view.getDefaultAvatarUndisclosedKey()));
    }

    private static String text(UserSettingDO row) {
        return row.getDeviceRegisterLimit() + " " + row.getIpRegisterLimit()
                + " " + row.getFollowingLimit() + " " + row.getFriendLimit();
    }

    private static String text(UserSettingCommand command) {
        return command.getDeviceRegisterLimit() + " " + command.getIpRegisterLimit()
                + " " + command.getFollowingLimit() + " " + command.getFriendLimit();
    }
}
