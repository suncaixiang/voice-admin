package com.voice.admin.web.auth;

import com.voice.admin.module.auth.model.request.AdminLoginDTO;
import com.voice.admin.system.model.AdminLoginCommand;
import com.voice.admin.system.service.AdminAuthService;
import com.voice.infrastructure.config.VoiceProperties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * 检查后台登录命令的来源字段和口令脱敏。
 *
 * @author scx
 */
class AdminAuthControllerTest {
    /**
     * 模拟未来请求新增来源字段。
     *
     * @author scx
     */
    public static class ExtendedLogin extends AdminLoginDTO {
        public String getIp() {
            return "192.0.2.1";
        }

        public String getUserAgent() {
            return "input";
        }
    }

    /** 登录命令必须使用真实连接地址和请求头。 */
    @Test
    void overridesSubmittedSourceAndHidesPassword() {
        AdminAuthController controller = new AdminAuthController();
        var service = mock(AdminAuthService.class);
        ReflectionTestUtils.setField(controller, "auth", service);
        ReflectionTestUtils.setField(controller, "properties", new VoiceProperties());
        var request = new ExtendedLogin();
        request.setUsername("demo");
        request.setPassword(java.util.UUID.randomUUID().toString());
        var http = new MockHttpServletRequest();
        http.setRemoteAddr("192.0.2.2");
        http.addHeader("User-Agent", "browser");
        controller.login(request, http, new MockHttpServletResponse());
        var command = ArgumentCaptor.forClass(AdminLoginCommand.class);
        verify(service).login(command.capture());
        assertEquals("demo", command.getValue().getUsername());
        assertEquals(request.getPassword(), command.getValue().getPassword());
        assertEquals("192.0.2.2", command.getValue().getIp());
        assertEquals("browser", command.getValue().getUserAgent());
        assertFalse(request.toString().contains(request.getPassword()));
        assertFalse(command.getValue().toString().contains(request.getPassword()));
    }
}
