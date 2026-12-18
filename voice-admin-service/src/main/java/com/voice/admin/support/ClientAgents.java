package com.voice.admin.support;

/**
 * 从 User-Agent 取出浏览器和操作系统名称。
 *
 * @author scx
 */
public final class ClientAgents {
    private ClientAgents() {
    }

    public static String browser(String userAgent) {
        String value = value(userAgent);
        // Edge 的标识里同时有 Chrome/，必须先判断 Edg。
        if (value.contains("Edg/")) {
            return "Edge";
        }
        // Chrome 的标识里同时有 Safari/，要排在 Safari 前面。
        if (value.contains("Chrome/")) {
            return "Chrome";
        }
        if (value.contains("Firefox/")) {
            return "Firefox";
        }
        if (value.contains("Safari/")) {
            return "Safari";
        }
        // 认不出时留空，登录日志不写一长串原始标识。
        return "";
    }

    public static String os(String userAgent) {
        String value = value(userAgent);
        if (value.contains("Windows")) {
            return "Windows";
        }
        if (value.contains("Mac OS")) {
            return "Mac";
        }
        // Android 的标识里含 Linux，必须先判断。
        if (value.contains("Android")) {
            return "Android";
        }
        // 手机和平板都记成 iOS，登录日志不区分机型。
        if (value.contains("iPhone") || value.contains("iPad")) {
            return "iOS";
        }
        if (value.contains("Linux")) {
            return "Linux";
        }
        return "";
    }

    private static String value(String userAgent) {
        // 没有 User-Agent 时按空串匹配，调用方不用再判空。
        return userAgent == null ? "" : userAgent;
    }
}
