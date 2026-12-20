package com.voice.admin.support;

import com.voice.admin.config.service.impl.AdminCountryServiceImpl;
import com.voice.admin.module.config.model.request.AdminCountryPageQuery;
import com.voice.admin.module.room.model.request.AdminRoomCreateDTO;
import com.voice.admin.module.room.model.request.AdminRoomPageQuery;
import com.voice.admin.module.system.model.request.AdminMenuSaveDTO;
import com.voice.admin.module.user.model.request.AdminMomentPageQuery;
import com.voice.admin.module.user.model.response.AdminMomentVO;
import com.voice.admin.room.service.impl.AdminRoomServiceImpl;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.AdminViews;
import com.voice.admin.system.dao.SysLinkMapper;
import com.voice.admin.system.dao.SysMenuMapper;
import com.voice.admin.system.dao.SysRoleMapper;
import com.voice.admin.system.dao.SysOperationLogMapper;
import com.voice.admin.system.dataobject.SysMenuDO;
import com.voice.admin.system.dataobject.SysOperationLogDO;
import com.voice.admin.system.dataobject.SysRoleDO;
import com.voice.admin.system.model.AdminOperationLogCommand;
import com.voice.admin.system.service.impl.AdminLogServiceImpl;
import com.voice.admin.system.service.impl.AdminMenuServiceImpl;
import com.voice.admin.system.service.impl.AdminRoleServiceImpl;
import com.voice.admin.user.service.impl.AdminMomentServiceImpl;
import com.voice.common.api.OffsetPage;
import com.voice.config.model.CountryQuery;
import com.voice.config.service.CountryService;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.room.model.RoomAdminQuery;
import com.voice.room.model.RoomView;
import com.voice.room.model.command.CreateRoomCommand;
import com.voice.room.service.RoomService;
import com.voice.user.model.AdminMomentView;
import com.voice.user.model.MomentImageView;
import com.voice.user.service.MomentService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证后台查询继承的分页参数及代建权限。
 *
 * @author scx
 */
class AdminMappingTest {
    /** 房间筛选沿用公共分页 Bean，房间号关联字段保留字符串格式。 */
    @Test
    void inheritedRoomPaginationAndRoleFlags() {
        var request = new AdminRoomPageQuery();
        request.setPage(4);
        request.setSize(30);
        request.setOwnerUserId("01234567");
        var result = request.clone(RoomAdminQuery.class);
        assertEquals(4, result.getPage());
        assertEquals(30, result.getSize());
        assertEquals("01234567", result.getOwnerUserId());
        var role = new SysRoleDO();
        role.setId(7L);
        role.setRoleCode("APP");
        role.setProtectedRole(1);
        var view = AdminViews.role(role);
        assertEquals(7L, view.getId());
        assertEquals("APP", view.getRoleCode());
        assertTrue(view.getProtectedRole());
    }

    /** 编辑菜单只改变可维护字段，原始创建人和当前操作人均不能被覆盖。 */
    @Test
    void menuUpdatesPreserveServerFields() {
        var service = new AdminMenuServiceImpl();
        var menus = mock(SysMenuMapper.class);
        var links = mock(SysLinkMapper.class);
        var invalidator = mock(PermissionCacheInvalidator.class);
        ReflectionTestUtils.setField(service, "menus", menus);
        ReflectionTestUtils.setField(service, "links", links);
        ReflectionTestUtils.setField(service, "policy", mock(ProtectedAdminPolicy.class));
        ReflectionTestUtils.setField(service, "invalidator", invalidator);
        var row = new SysMenuDO();
        row.setId(5L);
        row.setDeleted(0L);
        row.setCreatedBy(7L);
        row.setStatus("ENABLED");
        when(menus.selectById(5L)).thenReturn(row);
        when(links.listUserIdsByMenu(5L)).thenReturn(List.of(8L));
        var request = new AdminMenuSaveDTO();
        request.setMenuName(" New ");
        request.setMenuType("MENU");
        request.setVisible(0);
        var operator = new AdminOperator();
        operator.setUserId(9L);
        try {
            service.update(5L, request, operator);
        } finally {
            AdminAudit.take();
        }
        var saved = ArgumentCaptor.forClass(SysMenuDO.class);
        verify(menus).updateById(saved.capture());
        org.mockito.Mockito.verifyNoInteractions(invalidator, links);
        // 停用有权限码的菜单时必须立即刷新，重复停用不重复刷新。
        row.setPermissionCode("test:read");
        operator.setProtectedAdmin(true);
        try {
            service.changeStatus(5L, "DISABLED", operator);
            service.changeStatus(5L, "DISABLED", operator);
        } finally {
            AdminAudit.take();
        }
        verify(invalidator).invalidate(List.of(8L));
        assertEquals(5L, saved.getValue().getId());
        assertEquals(7L, saved.getValue().getCreatedBy());
        assertEquals(9L, saved.getValue().getUpdatedBy());
        assertEquals(0L, saved.getValue().getDeleted());
        assertEquals("New", saved.getValue().getMenuName());
        assertEquals(0, saved.getValue().getVisible());
    }

    /** 重排和重复提交不改变权限，仍校验菜单并保留审计。 */
    @Test
    void unchangedRoleMenusKeepPermissionVersion() {
        var service = new AdminRoleServiceImpl();
        var roles = mock(SysRoleMapper.class);
        var menus = mock(SysMenuMapper.class);
        var links = mock(SysLinkMapper.class);
        var invalidator = mock(PermissionCacheInvalidator.class);
        ReflectionTestUtils.setField(service, "roles", roles);
        ReflectionTestUtils.setField(service, "menus", menus);
        ReflectionTestUtils.setField(service, "links", links);
        ReflectionTestUtils.setField(service, "policy", mock(ProtectedAdminPolicy.class));
        ReflectionTestUtils.setField(service, "invalidator", invalidator);
        var role = new SysRoleDO();
        role.setDeleted(0L);
        when(roles.selectById(7L)).thenReturn(role);
        when(links.listMenuIds(7L)).thenReturn(List.of(1L, 2L));
        when(menus.activeRows(List.of(2L, 1L))).thenReturn(List.of(new SysMenuDO(), new SysMenuDO()));
        var operator = new AdminOperator();
        operator.setProtectedAdmin(true);
        try {
            service.authorize(7L, List.of(2L, 1L, 2L), operator);
            assertNotNull(AdminAudit.take());
        } finally {
            AdminAudit.take();
        }
        verify(menus).activeRows(List.of(2L, 1L));
        verify(links).listMenuIds(7L);
        org.mockito.Mockito.verifyNoMoreInteractions(links, invalidator);
    }

    /** 复制操作日志后仍要重新生成脱敏快照及服务端审计时间。 */
    @Test
    void sanitizesCopiedOperationLog() {
        var service = new AdminLogServiceImpl();
        var logs = mock(SysOperationLogMapper.class);
        ReflectionTestUtils.setField(service, "operationLogs", logs);
        var input = new AdminOperationLogCommand();
        input.setOperatorId(8L);
        input.setType("UPDATE");
        input.setModule("menu");
        input.setBeforeData("{\"token\":\"example\"}");
        input.setAfterData("{\"password\":\"example\"}");
        input.setElapsedMillis(50);
        service.operation(input);
        var saved = ArgumentCaptor.forClass(SysOperationLogDO.class);
        verify(logs).insert(saved.capture());
        assertEquals(8L, saved.getValue().getOperatorId());
        assertEquals("UPDATE", saved.getValue().getOperationType());
        assertEquals("menu", saved.getValue().getModule());
        assertEquals(50, saved.getValue().getElapsedMillis());
        assertEquals("{\"token\":\"*\"}", saved.getValue().getBeforeData());
        assertEquals("{\"password\":\"*\"}", saved.getValue().getAfterData());
        assertNotNull(saved.getValue().getOperatedAt());
    }

    /** 同时复制父类分页信息和子类筛选条件。 */
    @Test
    void countryPageIncludesInheritedFields() {
        CountryService countries = mock(CountryService.class);
        AdminCountryServiceImpl service = new AdminCountryServiceImpl();
        ReflectionTestUtils.setField(service, "countries", countries);
        when(countries.page(any())).thenReturn(new OffsetPage<>(List.of(), 0, 3, 15));
        AdminCountryPageQuery request = new AdminCountryPageQuery();
        request.setPage(3);
        request.setSize(15);
        request.setAlpha2("AE");
        request.setEnabled(0);
        service.page(request);

        // 停用状态的零值不能在转换时被当作未传。
        ArgumentCaptor<CountryQuery> query = ArgumentCaptor.forClass(CountryQuery.class);
        verify(countries).page(query.capture());
        assertEquals(3, query.getValue().getPage());
        assertEquals(15, query.getValue().getSize());
        assertEquals("AE", query.getValue().getAlpha2());
        assertEquals(0, query.getValue().getEnabled());
        assertNull(query.getValue().getDialCode());
    }

    /** 嵌套的图片列表必须转换为后台模型，不能直接返回 Core 图片。 */
    @Test
    void convertsImagesAndRetainsAuditFields() {
        MomentService moments = mock(MomentService.class);
        MediaStorageService storage = mock(MediaStorageService.class);
        AdminMomentServiceImpl service = new AdminMomentServiceImpl();
        ReflectionTestUtils.setField(service, "moments", moments);
        ReflectionTestUtils.setField(service, "storage", storage);
        AdminMomentView row = new AdminMomentView();
        row.setDeletedById("42");
        MomentImageView image = new MomentImageView();
        image.setObjectKey("cover");
        row.setImages(List.of(image));
        when(storage.publicUrl("cover")).thenReturn("https://cdn/cover");
        when(moments.adminPage(any())).thenReturn(new OffsetPage<>(List.of(row), 1, 1, 10));

        // 转换结果应同时保留审计信息、对象键及派生地址。
        AdminMomentVO result = service.page(new AdminMomentPageQuery()).items().getFirst();
        assertEquals("42", result.getDeletedById());
        assertEquals("cover", result.getImages().getFirst().getObjectKey());
        assertEquals("https://cdn/cover", result.getImages().getFirst().getUrl());
    }

    /** 代建允许空封面，保留指定房主并传递当前后台账号。 */
    @Test
    void roomCreationKeepsAdminPrivileges() {
        RoomService rooms = mock(RoomService.class);
        AdminRoomServiceImpl service = new AdminRoomServiceImpl();
        ReflectionTestUtils.setField(service, "rooms", rooms);
        ReflectionTestUtils.setField(service, "storage", mock(MediaStorageService.class));
        when(rooms.createByAdmin(any(), org.mockito.ArgumentMatchers.eq(9L))).thenReturn(new RoomView());
        AdminRoomCreateDTO request = new AdminRoomCreateDTO();
        request.setOwnerUserId("37261948");
        request.setRoomName("Night Talk");
        AdminContext.set(new AdminContext.Session(9L, "admin", "", false, true, java.util.Set.of()));
        try {
            service.create(request);
        } finally {
            AdminContext.clear();
            // 单元测试未经过审计切面，手动消费本线程快照。
            AdminAudit.take();
        }
        ArgumentCaptor<CreateRoomCommand> command = ArgumentCaptor.forClass(CreateRoomCommand.class);
        verify(rooms).createByAdmin(command.capture(), org.mockito.ArgumentMatchers.eq(9L));
        assertEquals("37261948", command.getValue().getOwnerUserId());
        assertEquals("Night Talk", command.getValue().getRoomName());
        assertNull(command.getValue().getCoverKey());
    }
}
