package com.voice.admin.auth;

import com.voice.admin.support.AdminRedisKeys;
import com.voice.common.error.BizException;
import com.voice.common.security.TokenCodec;
import com.voice.infrastructure.config.VoiceProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.redisson.Redisson;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.Config;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 仅连接显式指定的本机测试 Redis，验证令牌、权限和失败窗口的原子性。
 *
 * @author scx
 */
@EnabledIfSystemProperty(named = "voice.test.redis.port", matches = "[0-9]+")
class AdminSessionsTest {
    /** 本机临时 Redis。 */
    private static RedissonClient redis;
    /** 每个用例隔离键空间。 */
    private final String prefix = "auth:admin:it:" + UUID.randomUUID() + ":";
    /** 后台会话服务。 */
    private AdminSessions sessions;

    @BeforeAll
    static void connect() {
        Config config = new Config();
        config.setCodec(StringCodec.INSTANCE);
        config.useSingleServer().setAddress("redis://127.0.0.1:" + System.getProperty("voice.test.redis.port"));
        redis = Redisson.create(config);
    }

    @AfterAll
    static void shutdown() {
        redis.shutdown();
    }

    @BeforeEach
    void setUp() throws Exception {
        VoiceProperties properties = new VoiceProperties();
        properties.getSecurity().getToken().setAdminRedisKeyPrefix(prefix);
        sessions = new AdminSessions();
        var redisField = AdminSessions.class.getDeclaredField("redis");
        redisField.setAccessible(true);
        redisField.set(sessions, redis);
        var propertiesField = AdminSessions.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        propertiesField.set(sessions, properties);
    }

    @Test
    void issueStoresHashForTwoHours() {
        String token = sessions.issue(3, "admin", 7);
        String hash = TokenCodec.hash(token);
        assertEquals(3, sessions.authenticate(token).userId());
        assertTrue(redis.getBucket(AdminRedisKeys.token(prefix, hash)).remainTimeToLive() > 7100000);
        assertTrue(redis.getScoredSortedSet(AdminRedisKeys.user(prefix, 3)).remainTimeToLive() > 7100000);
    }

    @Test
    void renewExtendsBothKeys() {
        String hash = TokenCodec.hash(sessions.issue(3, "admin", 7));
        redis.getBucket(AdminRedisKeys.token(prefix, hash)).expire(java.time.Duration.ofSeconds(10));
        sessions.renew(3, hash);
        assertTrue(redis.getBucket(AdminRedisKeys.token(prefix, hash)).remainTimeToLive() > 7100000);
    }

    @Test
    void lateRenewCannotUndoLogout() {
        String token = sessions.issue(3, "admin", 7);
        sessions.revokeToken(3, TokenCodec.hash(token));
        sessions.renew(3, TokenCodec.hash(token));
        assertThrows(BizException.class, () -> sessions.authenticate(token));
        assertEquals(0, redis.getScoredSortedSet(AdminRedisKeys.user(prefix, 3)).size());
    }

    @Test
    void preservesIssuedVersionAcrossRenewal() {
        String token = sessions.issue(3, "admin", 7);
        sessions.renew(3, TokenCodec.hash(token));
        var principal = sessions.authenticate(token);
        principal.requireVersion(7L);
        assertThrows(BizException.class, () -> principal.requireVersion(8L));
    }

    @Test
    void missingTokenIsRejected() {
        assertThrows(BizException.class, () -> sessions.authenticate("not-a-token"));
    }

    @Test
    void stalePermissionFillDoesNotOverrideInvalidation() {
        sessions.storePermissions(3, 8, Set.of("old"));
        assertNull(sessions.cachedPermissions(3, 9));
    }

    @Test
    void loginFailLimitUsesExpiringWindow() {
        for (int i = 0; i < 5; i++) {
            sessions.recordLoginFail("admin", "1.1.1.1");
        }
        assertThrows(BizException.class, () -> sessions.checkLoginFail("admin", "1.1.1.1"));
        var failures = redis.getAtomicLong(AdminRedisKeys.loginFail(prefix, "admin", "1.1.1.1"));
        assertTrue(failures.remainTimeToLive() > 0);
        failures.expire(java.time.Duration.ofSeconds(30));
        sessions.recordLoginFail("admin", "1.1.1.1");
        assertTrue(failures.remainTimeToLive() <= 30000);
        sessions.clearLoginFail("admin", "1.1.1.1");
        sessions.checkLoginFail("admin", "1.1.1.1");
    }
}
