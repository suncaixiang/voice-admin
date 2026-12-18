package com.voice.admin.web.config;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.voice.admin.config.service.AdminUserSettingService;
import com.voice.admin.module.config.model.request.AdminUserSettingSaveDTO;
import com.voice.infrastructure.web.GlobalExceptionHandler;
import io.swagger.v3.core.converter.ModelConverters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashSet;
import java.util.List;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 核对用户设置修改接口的必填项、错误响应与 OpenAPI 声明。
 *
 * @author scx
 */
class AdminUserSettingControllerTest {
    /** Servlet 上下文内的用户设置保存路径。 */
    private static final String UPDATE = "/config/user-settings/update";
    /** 必须为正整数的四项上限。 */
    private static final List<String> LIMITS = List.of("deviceRegisterLimit", "ipRegisterLimit", "followingLimit", "friendLimit");
    /** 每次必须提交的五张运营图片。 */
    private static final List<String> IMAGES = List.of("defaultBackgroundKey", "defaultMomentKey",
            "defaultAvatarMaleKey", "defaultAvatarFemaleKey", "defaultAvatarUndisclosedKey");
    /** 校验失败时不应进入业务服务。 */
    private final AdminUserSettingService settings = mock(AdminUserSettingService.class);
    /** 通过实际请求绑定和异常处理链验证响应。 */
    private MockMvc mvc;

    /** 装配控制器及项目统一异常处理器。 */
    @BeforeEach
    void prepare() {
        var controller = new AdminUserSettingController();
        ReflectionTestUtils.setField(controller, "settings", settings);
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    /** 每次只移除一个字段，确认没有被其他字段的失败掩盖。 */
    @Test
    void rejectsOmittedAndNullFields() throws Exception {
        for (String field : requiredFields()) {
            ObjectNode body = complete();
            body.remove(field);
            assertInvalid(body, field);
            assertInvalid(body.putNull(field), field);
        }
        verifyNoInteractions(settings);
    }

    /** 拒绝空图、纯空白、过长的键以及非正数上限。 */
    @Test
    void rejectsInvalidValues() throws Exception {
        for (String field : IMAGES) {
            assertInvalid(complete().put(field, ""), field);
            assertInvalid(complete().put(field, "   "), field);
            assertInvalid(complete().put(field, "a".repeat(129)), field);
        }
        for (String field : LIMITS) {
            assertInvalid(complete().put(field, 0), field);
            assertInvalid(complete().put(field, -1), field);
        }
        verifyNoInteractions(settings);
    }

    /** 四项上限均可取最小值，完整请求只提交一次。 */
    @Test
    void acceptsCompleteSettings() throws Exception {
        mvc.perform(post(UPDATE).contentType(MediaType.APPLICATION_JSON).content(complete().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(settings).update(any());
    }

    /** 文档生成器必须把所有请求字段列入 required，前端才能据此标注表单。 */
    @Test
    void documentsAllRequiredFields() {
        var schema = ModelConverters.getInstance().read(AdminUserSettingSaveDTO.class).get("AdminUserSettingSaveDTO");
        assertEquals(requiredFields(), new HashSet<>(schema.getRequired()));
    }

    /** 统一错误码必须同时指出具体字段。 */
    private void assertInvalid(ObjectNode body, String field) throws Exception {
        mvc.perform(post(UPDATE).contentType(MediaType.APPLICATION_JSON).content(body.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(40000))
                .andExpect(jsonPath("$.message").value(startsWith(field + " ")));
    }

    /** 显式列出接口约定，避免直接从 DTO 读取漏标的字段。 */
    private static java.util.Set<String> requiredFields() {
        var required = new HashSet<>(LIMITS);
        required.addAll(IMAGES);
        return required;
    }

    /** 每个异常场景使用独立的完整请求，避免字段修改互相影响。 */
    private static ObjectNode complete() {
        var body = JsonNodeFactory.instance.objectNode();
        LIMITS.forEach(field -> body.put(field, 1));
        IMAGES.forEach(field -> body.put(field, "admin/20261216/aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.png"));
        return body;
    }
}
