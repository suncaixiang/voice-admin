package com.voice.admin.web.config;

import com.voice.admin.system.RequirePermission;
import io.swagger.v3.oas.models.Operation;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

/**
 * 把接口权限编码写进 Swagger，前端按这个编码控制按钮。
 *
 * @author scx
 */
@Component
public class AdminPermissionDoc implements OperationCustomizer {
    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        RequirePermission permission = handlerMethod.getMethodAnnotation(RequirePermission.class);
        // 没标权限的接口不改文档，避免给公开接口编一个空编码。
        if (permission == null || permission.value().isBlank()) {
            return operation;
        }
        String code = permission.value();
        operation.addExtension("x-permission-code", code);
        String line = "权限编码：" + code;
        String summary = operation.getSummary();
        // 没有摘要时用权限编码顶上，前端仍能看到这个按钮码。
        if (summary == null || summary.isBlank()) {
            operation.setSummary(line);
        } else if (!summary.contains(code)) {
            // 摘要里还没有这个编码时补上，按钮权限才能和文档对上。
            operation.setSummary(summary + "（" + code + "）");
        }
        String description = operation.getDescription();
        // 没有详细说明时用权限编码顶上，避免文档里只剩一句摘要。
        if (description == null || description.isBlank()) {
            operation.setDescription(line);
        } else if (!description.contains(code)) {
            // 详细说明保留原文，编码放在前面，方便和按钮权限对照。
            operation.setDescription(line + "\n\n" + description);
        }
        return operation;
    }
}
