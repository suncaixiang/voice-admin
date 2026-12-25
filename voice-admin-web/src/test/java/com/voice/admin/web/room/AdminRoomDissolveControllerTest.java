package com.voice.admin.web.room;

import com.voice.admin.room.service.impl.AdminRoomServiceImpl;
import com.voice.room.enums.RoomDissolveReviewStatus;
import com.voice.room.model.RoomDissolveQuery;
import com.voice.room.model.RoomDissolveView;
import com.voice.room.model.command.RoomDissolveReviewCommand;
import com.voice.room.service.RoomDissolveService;

import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminPermissionAspect;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.web.GlobalExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 运营解散申请列表和审核的权限、操作人及字段映射。
 *
 * @author scx
 */
class AdminRoomDissolveControllerTest {
    /** 只替换业务库服务。 */
    private final RoomDissolveService requests = mock(RoomDissolveService.class);
    /** 实际执行控制器、鉴权和参数校验。 */
    private MockMvc mvc;

    /** 将后台权限切面应用于控制器。 */
    @BeforeEach
    void setup() {
        var service = new AdminRoomServiceImpl();
        ReflectionTestUtils.setField(service, "dissolutions", requests);
        var controller = new AdminRoomController();
        ReflectionTestUtils.setField(controller, "rooms", service);
        var factory = new AspectJProxyFactory(controller);
        factory.addAspect(new AdminPermissionAspect());
        AdminRoomController proxy = factory.getProxy();
        mvc = MockMvcBuilders.standaloneSetup(proxy).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 只授予一个测试权限。 */
    private static void login(String permission) {
        AdminContext.set(new AdminContext.Session(17L, "operator", "hash", false, false, Set.of(permission)));
    }

    /** 清理权限上下文和审计摘要。 */
    @AfterEach
    void cleanup() {
        AdminContext.clear();
        AdminAudit.take();
    }

    /** 查询权限独立于直接解散权限，保留房间号前导零和大整数编号。 */
    @Test
    void listRequiresPermissionAndMapsFilters() throws Exception {
        String path = "/room/dissolve/list";
        login("room:dissolve");
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(requests);
        login("room:dissolve:list");
        var row = new RoomDissolveView();
        row.setId(9007199254740993L);
        row.setApplicantUserId("12345678");
        row.setRoomNo("0123456");
        row.setRoomName("Talk");
        row.setReviewStatus(RoomDissolveReviewStatus.REJECTED);
        row.setReviewerId(17L);
        row.setReviewRemark("重新核实");
        row.setCreated(java.time.LocalDateTime.of(2026, 12, 24, 10, 0));
        row.setExpireTime(row.getCreated().plusHours(48));
        row.setReviewedAt(row.getCreated().plusHours(1));
        when(requests.page(any())).thenReturn(new OffsetPage<>(List.of(row), 7, 2, 6));
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("""
                {"page":2,"size":6,"roomNo":"0123456","reviewStatus":"REJECTED"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].id").value("9007199254740993"))
                .andExpect(jsonPath("$.data.items[0].roomNo").value("0123456"))
                .andExpect(jsonPath("$.data.items[0].roomName").value("Talk"))
                .andExpect(jsonPath("$.data.items[0].applicantUserId").value("12345678"))
                .andExpect(jsonPath("$.data.items[0].reviewStatus").value("REJECTED"))
                .andExpect(jsonPath("$.data.items[0].reviewStatusName").value("审核拒绝"))
                .andExpect(jsonPath("$.data.items[0].reviewerId").value(17))
                .andExpect(jsonPath("$.data.items[0].reviewRemark").value("重新核实"))
                .andExpect(jsonPath("$.data.items[0].created").exists())
                .andExpect(jsonPath("$.data.items[0].expireTime").exists())
                .andExpect(jsonPath("$.data.items[0].reviewedAt").exists());
        var query = ArgumentCaptor.forClass(RoomDissolveQuery.class);
        verify(requests).page(query.capture());
        assertEquals("0123456", query.getValue().getRoomNo());
        assertEquals(RoomDissolveReviewStatus.REJECTED, query.getValue().getReviewStatus());
        assertEquals(2, query.getValue().getPage());
        assertEquals(6, query.getValue().getSize());
    }

    /** 房主注销由系统完成，可单独筛选，无人工审核人。 */
    @Test
    void filtersOwnerCancellation() throws Exception {
        login("room:dissolve:list");
        var row = new RoomDissolveView();
        row.setId(31L);
        row.setReviewStatus(RoomDissolveReviewStatus.OWNER_CANCELLED);
        when(requests.page(any())).thenReturn(new OffsetPage<>(List.of(row), 1, 1, 10));
        mvc.perform(post("/room/dissolve/list").contentType(MediaType.APPLICATION_JSON).content("""
                {"page":1,"size":10,"reviewStatus":"OWNER_CANCELLED"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].reviewStatus").value("OWNER_CANCELLED"))
                .andExpect(jsonPath("$.data.items[0].reviewStatusName").value("房主注销"))
                .andExpect(jsonPath("$.data.items[0].reviewerId").isEmpty());
        var query = ArgumentCaptor.forClass(RoomDissolveQuery.class);
        verify(requests).page(query.capture());
        assertEquals(RoomDissolveReviewStatus.OWNER_CANCELLED, query.getValue().getReviewStatus());
    }

    /** 审核人只能来自当前登录人，审计不收集审核备注。 */
    @Test
    void onlyReviewerCanDecide() throws Exception {
        String path = "/room/dissolve/review";
        String body = """
                {"id":"31","reviewStatus":"REJECTED","reviewerId":999,"reviewRemark":" 重新核实 "}
                """;
        for (String permission : List.of("room:dissolve:list", "room:dissolve")) {
            login(permission);
            mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(requests);
        login("room:dissolve:review");
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        verify(requests).review(new RoomDissolveReviewCommand(31L, RoomDissolveReviewStatus.REJECTED, 17L, "重新核实"));
        var audit = AdminAudit.take();
        assertEquals("31", audit.targetId());
        assertEquals("PENDING", audit.beforeData());
        assertEquals("REJECTED", audit.afterData());
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("""
                {"id":"32","reviewStatus":"APPROVED"}
                """)).andExpect(status().isOk());
        verify(requests).review(new RoomDissolveReviewCommand(32L, RoomDissolveReviewStatus.APPROVED, 17L, null));
    }

    /** 非法编号、空决定、未知状态、超长备注和不合法的房间号不能进入业务层。 */
    @Test
    void validatesBody() throws Exception {
        login("room:dissolve:review");
        for (var body : List.of("{}", "{\"id\":-1,\"reviewStatus\":\"APPROVED\"}", "{\"id\":1}",
                "{\"id\":1,\"reviewStatus\":\"INVALID\"}",
                "{\"id\":1,\"reviewStatus\":\"APPROVED\",\"reviewRemark\":\"" + "a".repeat(501) + "\"}")) {
            mvc.perform(post("/room/dissolve/review").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        login("room:dissolve:list");
        mvc.perform(post("/room/dissolve/list").contentType(MediaType.APPLICATION_JSON)
                .content("{\"roomNo\":\"12345\"}")).andExpect(status().isBadRequest());
        verifyNoInteractions(requests);
    }
}
