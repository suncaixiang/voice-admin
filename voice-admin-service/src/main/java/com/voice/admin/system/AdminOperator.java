package com.voice.admin.system;

import com.voice.admin.support.AdminContext;
import lombok.Data;

import java.util.Set;

/**
 * 一次后台写操作的操作人。账号、是否受保护、已有权限放在一起传，避免接口参数拆开。
 *
 * @author scx
 */
@Data
public class AdminOperator {
    /** 后台账号主键。 */
    private long userId;
    /** 持有启用中的受保护角色。 */
    private boolean protectedAdmin;
    /** 启用角色和启用菜单的权限并集。 */
    private Set<String> permissions;

    /**
     * 从当前登录会话取出写操作需要的字段。
     *
     * @param session 当前登录人
     * @return 操作人
     */
    public static AdminOperator of(AdminContext.Session session) {
        AdminOperator operator = new AdminOperator();
        operator.setUserId(session.userId());
        operator.setProtectedAdmin(session.protectedAdmin());
        operator.setPermissions(session.permissions() == null ? Set.of() : session.permissions());
        return operator;
    }
}
