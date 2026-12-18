package com.voice.admin.system;

import com.voice.admin.support.AdminContext;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * 每个受保护接口按自己的权限标识鉴权。
 *
 * @author scx
 */
@Aspect
@Component
public class AdminPermissionAspect {
    @Before("@annotation(permission)")
    public void check(RequirePermission permission) {
        AdminContext.Session session = AdminContext.require();
        // 受保护管理员不按单个权限码拦截。其他人必须持有这个接口自己的码。
        if (!session.protectedAdmin() && !session.permissions().contains(permission.value())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
    }
}
