package com.voice.admin.support;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;

import java.util.Set;

/**
 * 当前后台登录人。只在这一次请求里有效。
 *
 * @author scx
 */
public final class AdminContext {
    private static final ThreadLocal<Session> CURRENT = new ThreadLocal<>();

    private AdminContext() {
    }

    public static void set(Session session) {
        CURRENT.set(session);
    }

    public static Session require() {
        Session session = CURRENT.get();
        // 过滤链没放入登录人时，后面的鉴权不能拿空会话继续。
        if (session == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return session;
    }

    public static void clear() {
        CURRENT.remove();
    }

    /**
     *
     * @author scx
     * @param userId 后台账号主键
     * @param username 登录账号
     * @param tokenHash Token 的 SHA-256，用于退出和续期
     * @param mustChangePassword 重置密码后需要先改密
     * @param protectedAdmin 持有启用中的受保护角色
     * @param permissions 启用角色和启用菜单的权限并集
     */
    public record Session(
            /** 后台账号主键。 */
            long userId,
            /** 登录账号。 */
            String username,
            /** Token 的 SHA-256，用于退出和续期。 */
            String tokenHash,
            /** 重置密码后需要先改密。 */
            boolean mustChangePassword,
            /** 持有启用中的受保护角色。 */
            boolean protectedAdmin,
            /** 启用角色和启用菜单的权限并集。 */
            Set<String> permissions
    ) {
    }
}
