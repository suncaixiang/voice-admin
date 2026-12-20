package com.voice.admin.config.service.impl;

import com.voice.admin.module.config.model.request.AdminUserSettingSaveDTO;
import com.voice.admin.support.AdminAudit;
import com.voice.common.error.BizException;
import com.voice.config.dataobject.UserSettingDO;
import com.voice.config.model.command.UserSettingCommand;
import com.voice.config.service.UserSettingService;
import com.voice.infrastructure.media.ImageScene;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.user.dataobject.MediaResourceDO;
import com.voice.user.service.MediaResourceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 后台用户设置全量保存、字段映射和默认图上传场景校验。
 *
 * @author scx
 */
class AdminUserSettingServiceImplTest {
    /** 个人背景默认图，使用不同键验证字段没有互换。 */
    private static final String BACKGROUND = "admin/20261216/bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb.png";
    /** 动态默认图。 */
    private static final String MOMENT = "admin/20261216/cccccccccccccccccccccccccccccccc.png";
    /** 男生默认头像。 */
    private static final String MALE = "admin/20261216/dddddddddddddddddddddddddddddddd.png";
    /** 女生默认头像。 */
    private static final String FEMALE = "admin/20261216/eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee.png";
    /** 未透露性别的默认头像。 */
    private static final String UNDISCLOSED = "admin/20261216/ffffffffffffffffffffffffffffffff.png";
    /** 现有设置。 */
    private final UserSettingService settings = mock(UserSettingService.class);
    /** 仅运营上传的对象可设为默认图。 */
    private final MediaResourceService resources = mock(MediaResourceService.class);
    /** 模拟访问地址拼接。 */
    private final MediaStorageService storage = mock(MediaStorageService.class);
    /** 后台设置服务。 */
    private final AdminUserSettingServiceImpl service = new AdminUserSettingServiceImpl();

    /** 模拟审计切面取走本次线程绑定的快照。 */
    @AfterEach
    void clearAudit() {
        AdminAudit.take();
    }

    /** 详情仍返回地址和键，保存时即使已有背景也必须显式提交。 */
    @Test
    void rejectsOmittedBackgroundEvenWhenAlreadyConfigured() {
        prepare(BACKGROUND);
        when(storage.publicUrl(BACKGROUND)).thenReturn("background-url");
        var view = service.get();
        assertEquals(BACKGROUND, view.getDefaultBackgroundKey());
        assertEquals("background-url", view.getDefaultBackgroundUrl());
        var request = complete();
        request.setDefaultBackgroundKey(null);
        assertThrows(BizException.class, () -> service.update(request));
        request.setDefaultBackgroundKey("  ");
        assertThrows(BizException.class, () -> service.update(request));
        verify(settings, never()).update(any());
    }

    /** 用户背景、访问地址和未登记的运营图片不能作为全局默认图。 */
    @Test
    void requiresUploadedAdminBackground() {
        prepare(null);
        var request = complete();
        // 即使其余图片有效，背景错误也必须拒绝整次保存。
        request.setDefaultBackgroundKey(BACKGROUND.replace("admin/", "room-cover/"));
        assertThrows(BizException.class, () -> service.update(request));
        request.setDefaultBackgroundKey("https://cdn.example/" + BACKGROUND);
        assertThrows(BizException.class, () -> service.update(request));
        request.setDefaultBackgroundKey(BACKGROUND);
        when(resources.find(ImageScene.ADMIN, BACKGROUND)).thenReturn(null);
        assertThrows(BizException.class, () -> service.update(request));
        verify(settings, never()).update(any());
    }

    /** 全部九个字段必须正确映射，图片键保存前去掉首尾空白。 */
    @Test
    void savesAllLimitsAndImages() {
        prepare(null);
        var request = complete();
        request.setDefaultBackgroundKey(" " + BACKGROUND + " ");
        service.update(request);
        var saved = ArgumentCaptor.forClass(UserSettingCommand.class);
        verify(settings).update(saved.capture());
        var command = saved.getValue();
        assertEquals(5, command.getDeviceRegisterLimit());
        assertEquals(10, command.getIpRegisterLimit());
        assertEquals(1000, command.getFollowingLimit());
        assertEquals(500, command.getFriendLimit());
        assertEquals(BACKGROUND, command.getDefaultBackgroundKey());
        assertEquals(MOMENT, command.getDefaultMomentKey());
        assertEquals(MALE, command.getDefaultAvatarMaleKey());
        assertEquals(FEMALE, command.getDefaultAvatarFemaleKey());
        assertEquals(UNDISCLOSED, command.getDefaultAvatarUndisclosedKey());
    }

    /** 绑定用户设置与已上传资源查询。 */
    private void prepare(String key) {
        ReflectionTestUtils.setField(service, "settings", settings);
        ReflectionTestUtils.setField(service, "resources", resources);
        ReflectionTestUtils.setField(service, "storage", storage);
        var row = new UserSettingDO();
        row.setDefaultBackgroundKey(key);
        when(settings.get()).thenReturn(row);
        when(settings.update(any())).thenAnswer(call -> new com.voice.config.model.ConfigChange<>(
                row.clone(UserSettingCommand.class), call.getArgument(0, UserSettingCommand.class)));
        when(resources.find(eq(ImageScene.ADMIN), any())).thenReturn(new MediaResourceDO());
    }

    /** 构造包含全部上限和五个运营图片键的有效表单。 */
    private static AdminUserSettingSaveDTO complete() {
        var request = new AdminUserSettingSaveDTO();
        request.setDeviceRegisterLimit(5);
        request.setIpRegisterLimit(10);
        request.setFollowingLimit(1000);
        request.setFriendLimit(500);
        request.setDefaultBackgroundKey(BACKGROUND);
        request.setDefaultMomentKey(MOMENT);
        request.setDefaultAvatarMaleKey(MALE);
        request.setDefaultAvatarFemaleKey(FEMALE);
        request.setDefaultAvatarUndisclosedKey(UNDISCLOSED);
        return request;
    }
}
