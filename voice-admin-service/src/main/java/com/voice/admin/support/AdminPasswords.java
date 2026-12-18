package com.voice.admin.support;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 后台密码只保存 BCrypt 哈希。
 *
 * @author scx
 */
@Component
public class AdminPasswords {
    /** BCrypt 编码器。明文不保留。 */
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 生成密码哈希。明文不写日志。
     */
    public String hash(String raw) {
        return encoder.encode(raw);
    }

    /**
     * 核对明文和哈希。
     */
    public boolean matches(String raw, String hash) {
        // 缺明文或库存哈希时无法核对，按不匹配处理，避免把空值送进编码器。
        if (raw == null || hash == null || hash.isBlank()) {
            return false;
        }
        return encoder.matches(raw, hash);
    }
}
