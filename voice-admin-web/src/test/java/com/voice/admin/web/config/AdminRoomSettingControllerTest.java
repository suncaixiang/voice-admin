package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminRoomSettingService;
import com.voice.admin.module.config.model.request.AdminRoomSettingSaveDTO;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.RequirePermission;
import com.voice.infrastructure.web.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证独立房间设置的权限、管理员数量边界和审计声明。
 *
 * @author scx
 */
class AdminRoomSettingControllerTest {
    /** 仅替换业务服务，保留 HTTP 参数校验。 */
    private final AdminRoomSettingService settings = mock(AdminRoomSettingService.class);
    /** 测试表单入口。 */
    private MockMvc mvc;

    /** 使用真实异常处理器生成错误响应。 */
    @BeforeEach
    void prepare() {
        var controller = new AdminRoomSettingController();
        ReflectionTestUtils.setField(controller, "settings", settings);
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 查询、修改必须分别授权，只有保存操作记录变更日志。 */
    @Test
    void permissionsAndAudit() throws Exception {
        var type = AdminRoomSettingController.class;
        var read = type.getMethod("get");
        var write = type.getMethod("update", AdminRoomSettingSaveDTO.class);
        assertEquals("config:room-setting:detail", read.getAnnotation(RequirePermission.class).value());
        assertEquals("config:room-setting:update", write.getAnnotation(RequirePermission.class).value());
        assertNotNull(write.getAnnotation(AdminOperation.class));
        mvc.perform(post("/config/room-settings/detail")).andExpect(status().isOk());
        verify(settings).get();
    }

    /** 管理员人数须为正整数，允许配置超过默认名额的值。 */
    @Test
    void enforcesAdminLimit() throws Exception {
        String body = """
                {"defaultRoomCoverKey":"admin/20261217/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png",
                 "adminLimit":%d,"defaultSeatCount":12,"defaultSeatMode":"QUEUE","defaultQueueMode":"AUTO"}
                """;
        String path = "/config/room-settings/update";
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body.formatted(-1)))
                .andExpect(status().isBadRequest());
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body.formatted(0)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(settings);
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body.formatted(200)))
                .andExpect(status().isOk());
        verify(settings).update(any());
    }
}
