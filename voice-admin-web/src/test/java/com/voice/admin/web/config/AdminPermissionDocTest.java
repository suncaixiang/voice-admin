package com.voice.admin.web.config;

import com.voice.admin.system.RequirePermission;
import io.swagger.v3.oas.models.Operation;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author scx
 */
class AdminPermissionDocTest {
    private final AdminPermissionDoc doc = new AdminPermissionDoc();

    @Test
    void permissionCodeShowsOnTheOperation() throws NoSuchMethodException {
        Operation operation = new Operation().summary("账号列表").description("分页查询账号");
        HandlerMethod handler = new HandlerMethod(new Sample(), Sample.class.getMethod("list"));

        doc.customize(operation, handler);

        assertEquals("账号列表（system:user:list）", operation.getSummary());
        assertTrue(operation.getDescription().startsWith("权限编码：system:user:list"));
        assertEquals("system:user:list", operation.getExtensions().get("x-permission-code"));
    }

    @Test
    void openApiStaysUnchangedWithoutPermission() throws NoSuchMethodException {
        Operation operation = new Operation().summary("当前账号");
        HandlerMethod handler = new HandlerMethod(new Sample(), Sample.class.getMethod("profile"));

        doc.customize(operation, handler);

        assertEquals("当前账号", operation.getSummary());
        assertNull(operation.getDescription());
        assertNull(operation.getExtensions());
    }

    static class Sample {
        @RequirePermission("system:user:list")
        public void list() {
        }

        public void profile() {
        }
    }
}
