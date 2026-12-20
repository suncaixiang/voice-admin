package com.voice.admin.config.service.impl;

import com.voice.admin.module.config.model.request.AdminRoomSettingSaveDTO;
import com.voice.admin.support.AdminAudit;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.room.model.RoomSetting;
import com.voice.room.service.RoomSettingService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证房间设置详情、更新参数和审计快照各自使用正确的数据。
 *
 * @author scx
 */
class AdminRoomSettingServiceImplTest {
    /** 运营封面对象键。 */
    private static final String COVER = "admin/20261217/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png";
    /** 模拟全局房间配置服务。 */
    private final RoomSettingService settings = mock(RoomSettingService.class);
    /** 后台服务保留真实转换。 */
    private final AdminRoomSettingServiceImpl service = new AdminRoomSettingServiceImpl();

    /** 预置一份与待提交表单不同的配置。 */
    @BeforeEach
    void prepare() {
        var storage = mock(MediaStorageService.class);
        ReflectionTestUtils.setField(service, "settings", settings);
        ReflectionTestUtils.setField(service, "storage", storage);
        var row = new RoomSetting();
        row.setAdminLimit(10);
        row.setDefaultSeatMode("FREE");
        row.setDefaultQueueMode("AUTO");
        row.setDefaultSeatCount(12);
        row.setDefaultRoomCoverKey(COVER);
        when(settings.get()).thenReturn(row);
        when(settings.update(org.mockito.ArgumentMatchers.any())).thenAnswer(call -> {
            RoomSetting saved = call.getArgument(0);
            saved.setDefaultSeatMode("FREE");
            return new com.voice.config.model.ConfigChange<>(row, saved);
        });
        when(storage.publicUrl(COVER)).thenReturn("cover-url");
    }

    /** 释放测试线程的审计上下文。 */
    @AfterEach
    void clear() {
        AdminAudit.take();
    }

    /** 地址由存储服务生成，提交时使用原始键。 */
    @Test
    void readsCoverAndDefaults() {
        var view = service.get();
        assertEquals(COVER, view.getDefaultRoomCoverKey());
        assertEquals("cover-url", view.getDefaultRoomCoverUrl());
        assertEquals(10, view.getAdminLimit());
        assertEquals(12, view.getDefaultSeatCount());
        assertEquals("FREE", view.getDefaultSeatMode());
        assertEquals("AUTO", view.getDefaultQueueMode());
    }

    /** 新值和原值分别进入审计，未修改的上麦方式保留原设置。 */
    @Test
    void mapsSettingsAndRecordsAudit() {
        var request = new AdminRoomSettingSaveDTO();
        request.setAdminLimit(5);
        request.setDefaultRoomCoverKey(COVER);
        request.setDefaultSeatCount(6);
        request.setDefaultQueueMode("MANUAL");
        service.update(request);
        verify(settings, org.mockito.Mockito.never()).get();
        var saved = ArgumentCaptor.forClass(RoomSetting.class);
        verify(settings).update(saved.capture());
        assertEquals(COVER, saved.getValue().getDefaultRoomCoverKey());
        assertEquals(5, saved.getValue().getAdminLimit());
        assertEquals(6, saved.getValue().getDefaultSeatCount());
        assertEquals("MANUAL", saved.getValue().getDefaultQueueMode());
        var audit = AdminAudit.take();
        assertEquals("1", audit.targetId());
        assertTrue(audit.beforeData().contains("管理员上限=10"));
        assertTrue(audit.afterData().contains("管理员上限=5"));
        assertTrue(audit.afterData().contains("上麦方式=FREE"));
    }
}
