package com.voice.admin.support;

/**
 * 后台 Redis 键。前缀必须是 auth:admin:，和 APP 的 auth:app: 从第一段分开。
 *
 * @author scx
 */
public final class AdminRedisKeys {
    private AdminRedisKeys() {
    }

    /**
     * 拒绝 APP 前缀和空前缀。测试前缀 auth:admin:it: 也能通过。
     */
    public static String requirePrefix(String prefix) {
        if (prefix == null || !prefix.startsWith("auth:admin:")) {
            throw new IllegalStateException("admin redis prefix must start with auth:admin:");
        }
        return prefix;
    }

    public static String token(String prefix, String hash) {
        return requirePrefix(prefix) + "token-v2:" + hash;
    }

    public static String user(String prefix, long userId) {
        return requirePrefix(prefix) + "user-z:" + userId;
    }

    public static String permission(String prefix, long userId) {
        return requirePrefix(prefix) + "perm:" + userId;
    }

    public static String loginFail(String prefix, String username, String ip) {
        return requirePrefix(prefix) + "login-fail:" + username + ":" + ip;
    }
}
