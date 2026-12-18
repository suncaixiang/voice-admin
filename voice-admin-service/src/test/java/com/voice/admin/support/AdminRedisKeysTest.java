package com.voice.admin.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author scx
 */
class AdminRedisKeysTest {
    @Test
    void rejectsAppPrefix() {
        assertThrows(IllegalStateException.class, () -> AdminRedisKeys.requirePrefix("auth:app:"));
        assertThrows(IllegalStateException.class, () -> AdminRedisKeys.token("auth:app:", "abc"));
    }

    @Test
    void buildsAdminKeys() {
        assertEquals("auth:admin:token-v2:abc", AdminRedisKeys.token("auth:admin:", "abc"));
        assertEquals("auth:admin:user-z:7", AdminRedisKeys.user("auth:admin:", 7));
        assertEquals("auth:admin:perm:7", AdminRedisKeys.permission("auth:admin:", 7));
        assertEquals("auth:admin:it:run:login-fail:admin:1.1.1.1", AdminRedisKeys.loginFail("auth:admin:it:run:", "admin", "1.1.1.1"));
    }
}
