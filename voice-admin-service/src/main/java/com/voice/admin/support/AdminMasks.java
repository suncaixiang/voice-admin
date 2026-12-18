package com.voice.admin.support;

/**
 * 日志里的密码和 Token 换成星号。
 *
 * @author scx
 */
public final class AdminMasks {
    private AdminMasks() {
    }

    public static String mask(String text) {
        // 没有正文可打码。原样返回，避免把空日志写成星号。
        if (text == null || text.isEmpty()) {
            return text;
        }
        // 只替换口令和 Token 字段。其余请求体还要留在操作日志里对照。
        return text.replaceAll(
                "(?i)\"(password|oldPassword|newPassword|token|passwordHash)\"\\s*:\\s*\"[^\"]*\"",
                "\"$1\":\"*\"");
    }
}
