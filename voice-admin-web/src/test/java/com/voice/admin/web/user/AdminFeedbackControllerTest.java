package com.voice.admin.web.user;

import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminPermissionAspect;
import com.voice.admin.user.service.impl.AdminFeedbackServiceImpl;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.infrastructure.web.GlobalExceptionHandler;
import com.voice.user.model.AdminFeedbackQuery;
import com.voice.user.model.AdminFeedbackView;
import com.voice.user.service.UserFeedbackService;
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
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 运营后台问题反馈的查看权限、筛选参数和附件展示地址。
 *
 * @author scx
 */
class AdminFeedbackControllerTest {
    /** 模拟用户库中已提交的反馈。 */
    private final UserFeedbackService feedback = mock(UserFeedbackService.class);
    /** 图片和视频共用媒体地址转换。 */
    private final MediaStorageService storage = mock(MediaStorageService.class);
    /** 使用实际的后台鉴权切面。 */
    private MockMvc mvc;

    /** 组装真实的控制器、权限切面和后台服务。 */
    @BeforeEach
    void setup() {
        var service = new AdminFeedbackServiceImpl();
        ReflectionTestUtils.setField(service, "feedback", feedback);
        ReflectionTestUtils.setField(service, "storage", storage);
        var controller = new AdminFeedbackController();
        ReflectionTestUtils.setField(controller, "feedback", service);
        var factory = new AspectJProxyFactory(controller);
        factory.addAspect(new AdminPermissionAspect());
        AdminFeedbackController proxy = factory.getProxy();
        mvc = MockMvcBuilders.standaloneSetup(proxy).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 清除本次请求的运营账号。 */
    @AfterEach
    void clear() {
        AdminContext.clear();
    }

    /** 未登录和只有动态权限的运营账号都不能接触反馈数据。 */
    @Test
    void blocksOtherOperatorsBeforeReading() throws Exception {
        mvc.perform(post("/user/feedback/list").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        login("user:moment:list");
        mvc.perform(post("/user/feedback/list").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(feedback, storage);
    }

    /** 按问题类型筛选，保留提交人和联系方式的前导零，附件只返回有序地址。 */
    @Test
    void filtersAndDisplaysSubmittedMedia() throws Exception {
        login("user:feedback:list");
        var row = new AdminFeedbackView();
        row.setId(9L);
        row.setUserId("01234567");
        row.setIssueType("CHAT");
        row.setDescription("聊天异常");
        row.setWhatsapp("00128");
        row.setAppVersion("1.2.3");
        row.setPlatform("ANDROID");
        row.setDeviceModel("SM-S928B");
        row.setOsVersion("15");
        row.setLanguage("zh-CN");
        row.setObjectKeys(List.of("feedback/clip.mov", "feedback/photo.png"));
        when(storage.publicUrl("feedback/clip.mov")).thenReturn("https://cdn.example.invalid/feedback/clip.mov");
        when(storage.publicUrl("feedback/photo.png")).thenReturn("https://cdn.example.invalid/feedback/photo.png");
        // 同一页包含有附件和纯文字反馈，空列表不能序列化为 null。
        var text = new AdminFeedbackView();
        text.setId(8L);
        text.setUserId("87654321");
        text.setIssueType("CHAT");
        when(feedback.page(any())).thenReturn(new OffsetPage<>(List.of(row, text), 5, 2, 3));
        mvc.perform(post("/user/feedback/list").contentType(MediaType.APPLICATION_JSON).content("""
                {"issueType":"CHAT","page":2,"size":3}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.items[0].userId").value("01234567"))
                .andExpect(jsonPath("$.data.items[0].description").value("聊天异常"))
                .andExpect(jsonPath("$.data.items[0].whatsapp").value("00128"))
                .andExpect(jsonPath("$.data.items[0].appVersion").value("1.2.3"))
                .andExpect(jsonPath("$.data.items[0].platform").value("ANDROID"))
                .andExpect(jsonPath("$.data.items[0].deviceModel").value("SM-S928B"))
                .andExpect(jsonPath("$.data.items[0].osVersion").value("15"))
                .andExpect(jsonPath("$.data.items[0].language").value("zh-CN"))
                .andExpect(jsonPath("$.data.items[0].deviceId").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.items[1].appVersion").doesNotExist())
                .andExpect(jsonPath("$.data.items[1].deviceModel").doesNotExist())
                .andExpect(jsonPath("$.data.items[1].osVersion").doesNotExist())
                .andExpect(jsonPath("$.data.items[1].platform").doesNotExist())
                .andExpect(jsonPath("$.data.items[1].language").doesNotExist())
                .andExpect(jsonPath("$.data.items[0].urlList.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].urlList[0]").value("https://cdn.example.invalid/feedback/clip.mov"))
                .andExpect(jsonPath("$.data.items[0].urlList[1]").value("https://cdn.example.invalid/feedback/photo.png"))
                .andExpect(jsonPath("$.data.items[0].attachments").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.items[0].objectKeys").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.items[1].userId").value("87654321"))
                .andExpect(jsonPath("$.data.items[1].urlList").isArray())
                .andExpect(jsonPath("$.data.items[1].urlList").isEmpty());
        var captor = ArgumentCaptor.forClass(AdminFeedbackQuery.class);
        verify(feedback).page(captor.capture());
        var query = captor.getValue();
        assertEquals("CHAT", query.getIssueType());
        assertEquals(2, query.getPage());
        assertEquals(3, query.getSize());
        verify(storage).publicUrl("feedback/clip.mov");
        verify(storage).publicUrl("feedback/photo.png");
        verifyNoMoreInteractions(storage);
    }

    /** 登录问题没有提交账号时，后台保留空用户号和空附件列表。 */
    @Test
    void listsAnonymousLoginFeedback() throws Exception {
        login("user:feedback:list");
        var row = new AdminFeedbackView();
        row.setIssueType("LOGIN_REGISTRATION");
        row.setDescription("无法登录");
        row.setDeviceModel("iPhone 15 Pro");
        row.setObjectKeys(List.of());
        when(feedback.page(any())).thenReturn(new OffsetPage<>(List.of(row), 1, 1, 20));
        mvc.perform(post("/user/feedback/list").contentType(MediaType.APPLICATION_JSON).content("""
                {"issueType":"LOGIN_REGISTRATION"}
                """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].issueType").value("LOGIN_REGISTRATION"))
                .andExpect(jsonPath("$.data.items[0].userId").isEmpty())
                .andExpect(jsonPath("$.data.items[0].deviceModel").value("iPhone 15 Pro"))
                .andExpect(jsonPath("$.data.items[0].urlList").isEmpty());
        verifyNoInteractions(storage);
    }

    /** 只授予一个普通菜单权限，避免超级管理员绕过鉴权。 */
    private static void login(String permission) {
        AdminContext.set(new AdminContext.Session(1L, "operator", "test", false, false, Set.of(permission)));
    }

    /** 校验问题类型顺序和显示文案。 */
    @Test
    void listsIssueTypes() throws Exception {
        login("user:moment:list");
        mvc.perform(post("/user/feedback/issue-types")).andExpect(status().isForbidden());
        login("user:feedback:list");
        mvc.perform(post("/user/feedback/issue-types")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(8))
                .andExpect(jsonPath("$.data[1].issueType").value("VOICE_ROOM"))
                .andExpect(jsonPath("$.data[1].label").value("语音房"));
    }
}
