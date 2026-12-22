package com.voice.admin.web.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminPermissionAspect;
import com.voice.admin.user.service.impl.AdminReportAssembler;
import com.voice.admin.user.service.impl.AdminReportServiceImpl;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.infrastructure.web.GlobalExceptionHandler;
import com.voice.user.enums.ReportMessageType;
import com.voice.user.enums.ReportReasonType;
import com.voice.user.enums.ReportSource;
import com.voice.user.enums.ReportStatus;
import com.voice.user.model.AdminReportQuery;
import com.voice.user.model.AdminReportView;
import com.voice.user.model.ReportAttachment;
import com.voice.user.model.ReportSnapshot;
import com.voice.user.model.command.HandleReportCommand;
import com.voice.user.service.UserReportService;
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
 * 后台查看和处理分别鉴权，检查查询白名单与证据的 CDN 地址。
 *
 * @author scx
 */
class AdminReportControllerTest {
    /** 模拟业务库。 */
    private final UserReportService reports = mock(UserReportService.class);
    /** 不访问真实对象存储。 */
    private final MediaStorageService storage = mock(MediaStorageService.class);
    /** 真实控制器、权限拦截和展示逻辑。 */
    private MockMvc mvc;

    /** 将权限切面放在控制器前。 */
    @BeforeEach
    void setup() {
        var assembler = new AdminReportAssembler();
        ReflectionTestUtils.setField(assembler, "storage", storage);
        ReflectionTestUtils.setField(assembler, "json", new ObjectMapper());
        var service = new AdminReportServiceImpl();
        ReflectionTestUtils.setField(service, "reports", reports);
        ReflectionTestUtils.setField(service, "assembler", assembler);
        var controller = new AdminReportController();
        ReflectionTestUtils.setField(controller, "reports", service);
        var factory = new AspectJProxyFactory(controller);
        factory.addAspect(new AdminPermissionAspect());
        AdminReportController proxy = factory.getProxy();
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

    /** 列表测试和详情测试使用同一来源。 */
    private static AdminReportView item() {
        var item = new AdminReportView();
        item.setId(31L);
        item.setReporterUserId("01234567");
        item.setReasonType(ReportReasonType.SPAM);
        item.setSource(ReportSource.PRIVATE_MESSAGE);
        item.setStatus(ReportStatus.PENDING);
        return item;
    }

    /** 原因和举报人筛选保留页码，列表不分发证据及内部备注。 */
    @Test
    void appliesOnlyReportFilters() throws Exception {
        login("user:report:list");
        when(reports.page(any())).thenReturn(new OffsetPage<>(List.of(item()), 7, 2, 6));
        mvc.perform(post("/user/report/list").contentType(MediaType.APPLICATION_JSON).content("""
                {"page":2,"size":6,"reporterUserId":"01234567","reasonType":"SPAM"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].status").value("PENDING"))
                .andExpect(jsonPath("$.data.items[0].statusName").value("待处理"))
                .andExpect(jsonPath("$.data.items[0].sourceName").value("私聊消息"))
                .andExpect(jsonPath("$.data.items[0].reasonName").value("垃圾信息及广告"))
                .andExpect(jsonPath("$.data.items[0].targetType").value("PRIVATE_MESSAGE"))
                .andExpect(jsonPath("$.data.items[0].contentSnapshot").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.items[0].overdue").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.items[0].attachments").doesNotHaveJsonPath());
        var query = ArgumentCaptor.forClass(AdminReportQuery.class);
        verify(reports).page(query.capture());
        assertEquals(2, query.getValue().getPage());
        assertEquals(6, query.getValue().getSize());
        assertEquals("01234567", query.getValue().getReporterUserId());
        assertEquals(ReportReasonType.SPAM, query.getValue().getReasonType());
        mvc.perform(post("/user/report/reason-types")).andExpect(jsonPath("$.data.length()").value(10));
        verifyNoInteractions(storage);
    }

    /** 仅查看权限可获取详情。消息原图和附件分别按对象键生成 CDN 地址。 */
    @Test
    void returnsMediaUrlsOnlyForAuthorizedDetail() throws Exception {
        var row = item();
        var snapshot = new ReportSnapshot();
        snapshot.setMessageType(ReportMessageType.IMAGE);
        snapshot.setContent("messageKey");
        snapshot.setOrigin(ReportSnapshot.Origin.CLIENT);
        row.setContentSnapshot(snapshot);
        row.setAttachments(List.of(new ReportAttachment("clipKey", "video/mp4")));
        when(storage.publicUrl("clipKey")).thenReturn("https://cdn.example.invalid/clipKey");
        when(storage.publicUrl("messageKey")).thenReturn("https://cdn.example.invalid/messageKey");
        when(reports.detail(31L)).thenReturn(row);
        String path = "/user/report/detail";
        login("user:report:handle");
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{\"id\":31}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(reports, storage);
        login("user:report:list");
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{\"id\":31}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.snapshot").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.contentSnapshot.contentUrl").value("https://cdn.example.invalid/messageKey"))
                .andExpect(jsonPath("$.data.contentSnapshot.origin").value("CLIENT"))
                .andExpect(jsonPath("$.data.contentSnapshot.content").value("messageKey"))
                .andExpect(jsonPath("$.data.attachments[0].objectKey").value("clipKey"))
                .andExpect(jsonPath("$.data.attachments[0].url").value("https://cdn.example.invalid/clipKey"));
    }

    /** 处理人员来自登录会话，不能冒用表单中的用户号。 */
    @Test
    void requiresHandlePermissionAndBindsOperator() throws Exception {
        String body = "{\"id\":\"31\",\"handlerId\":99,\"remark\":\"内部处理\"}";
        String path = "/user/report/handle";
        login("user:report:list");
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        verifyNoInteractions(reports);
        login("user:report:handle");
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0)).andExpect(jsonPath("$.data").isEmpty());
        verify(reports).handle(new HandleReportCommand(31L, 17L, "内部处理"));
        var audit = AdminAudit.take();
        assertEquals("31", audit.targetId());
        assertEquals("PENDING", audit.beforeData());
        assertEquals("COMPLETED", audit.afterData());
    }

    /** 只传举报编号即可完成，缺少编号时不得调用业务服务。 */
    @Test
    void acceptsIdOnlyAndRequiresValidId() throws Exception {
        login("user:report:handle");
        String path = "/user/report/handle";
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(reports);
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{\"id\":\"31\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        verify(reports).handle(new HandleReportCommand(31L, 17L, null));
    }
}
