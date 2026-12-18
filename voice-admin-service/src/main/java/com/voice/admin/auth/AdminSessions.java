package com.voice.admin.auth;

import java.util.List;
import com.voice.infrastructure.redis.RedisScripts;
import com.voice.admin.support.AdminRedisKeys;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.common.security.TokenCodec;
import com.voice.infrastructure.config.VoiceProperties;
import jakarta.annotation.Resource;
import org.redisson.api.BatchOptions;
import org.redisson.api.RBatch;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Set;

/**
 * 后台只有一张 Token，保存在 auth:admin: 下，有效期 2 小时。
 *
 * @author scx
 */
@Service
public class AdminSessions {
    /** 签发令牌并写入账号索引。 */
    private static final String ISSUE_SCRIPT = RedisScripts.load("admin/session-issue.lua");
    /** 续期时复核令牌归属。 */
    private static final String RENEW_SCRIPT = RedisScripts.load("admin/session-renew.lua");
    /** 按账号索引校验归属并撤销令牌。 */
    private static final String REVOKE_SCRIPT = RedisScripts.load("admin/session-revoke.lua");
    /** Token 有效期，固定 2 小时。 */
    private static final Duration TOKEN_TTL = Duration.ofHours(2);
    /** 权限缓存有效期。 */
    private static final Duration PERMISSION_TTL = Duration.ofSeconds(60);
    /** 登录失败计数窗口。 */
    private static final Duration LOGIN_FAIL_WINDOW = Duration.ofMinutes(10);
    /** 窗口内允许的失败次数。 */
    private static final int LOGIN_FAIL_LIMIT = 5;
    /** 签发 Token 用的随机数。 */
    private final SecureRandom random = new SecureRandom();
    /** 后台 Redis。键前缀是 auth:admin:。 */
    @Resource
    private RedissonClient redis;
    /** 读取后台 Redis 前缀。 */
    @Resource
    private VoiceProperties properties;

    /**
     * 签发 Token。Redis 只存哈希，明文只返回给这次登录。
     *
     * @param userId 后台账号主键
     * @param username 登录账号
     * @param version 签发时数据库中的登录版本
     * @return 明文 Token
     */
    public String issue(long userId, String username, long version) {
        String token = TokenCodec.newToken(random);
        String hash = TokenCodec.hash(token);
        RedisScripts.number(redis, ISSUE_SCRIPT, sessionKeys(userId, hash), hash,
                Long.toString(TOKEN_TTL.toMillis()), userId + "\n" + version + "\n" + username);
        return token;
    }

    /**
     * 按 Token 找到账号。过期或不存在时视为登录失效。
     */
    public Principal authenticate(String token) {
        // 长度或字符不对的串不是签发过的 Token，不必查 Redis。
        if (!TokenCodec.acceptable(token)) {
            throw new BizException(ErrorCode.ACCESS_TOKEN_INVALID_OR_EXPIRED);
        }
        String hash = TokenCodec.hash(token);
        String raw = redis.<String>getBucket(AdminRedisKeys.token(prefix(), hash)).get();
        // 过期、退出和作废都会删键。和格式错误用同一个码，避免探测这张 Token 是否存在过。
        if (raw == null || raw.isBlank()) {
            throw new BizException(ErrorCode.ACCESS_TOKEN_INVALID_OR_EXPIRED);
        }
        String[] parts = raw.split("\\n", 3);
        // 旧版令牌缺少版本时按初始版本处理，账号首次撤销后自然失效。
        long version = parts.length == 3 ? Long.parseLong(parts[1]) : 0L;
        return new Principal(Long.parseLong(parts[0]), hash, version);
    }

    /**
     * Token 有效秒数，与签发时使用的有效期相同。
     *
     * @return 秒数
     */
    public long tokenTtlSeconds() {
        return TOKEN_TTL.toSeconds();
    }

    /**
     * 操作成功后把这张 Token 的过期时间重新算成 2 小时。
     */
    public void renew(long userId, String tokenHash) {
        RedisScripts.number(redis, RENEW_SCRIPT, sessionKeys(userId, tokenHash), tokenHash,
                Long.toString(TOKEN_TTL.toMillis()), Long.toString(userId));
    }

    /** 令牌键和账号索引键在三个入口中保持相同的顺序。 */
    private List<String> sessionKeys(long userId, String hash) {
        return List.of(AdminRedisKeys.token(prefix(), hash), AdminRedisKeys.user(prefix(), userId));
    }

    /**
     * 退出当前 Token。
     */
    public void revokeToken(long userId, String tokenHash) {
        RedisScripts.number(redis, REVOKE_SCRIPT, sessionKeys(userId, tokenHash), tokenHash);
    }

    /**
     * 连续失败达到上限后拒绝继续尝试。
     */
    public void checkLoginFail(String username, String ip) {
        long count = redis.getAtomicLong(AdminRedisKeys.loginFail(prefix(), username, ip)).get();
        // 键不存在表示这个窗口里还没失败。达到上限后不再验密码，避免继续撞库。
        if (count >= LOGIN_FAIL_LIMIT) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS);
        }
    }

    /**
     * 记录一次失败。窗口从第一次失败开始算 10 分钟。
     */
    public void recordLoginFail(String username, String ip) {
        String key = AdminRedisKeys.loginFail(prefix(), username, ip);
        // 原子批次内仅首次创建带有效期的计数器，后续自增保留原有到期时间。
        RBatch batch = redis.createBatch(BatchOptions.defaults()
                .executionMode(BatchOptions.ExecutionMode.IN_MEMORY_ATOMIC));
        batch.<String>getBucket(key).setIfAbsentAsync("0", LOGIN_FAIL_WINDOW);
        batch.getAtomicLong(key).incrementAndGetAsync();
        batch.execute();
    }

    /** 登录成功后清除对应来源的失败记录。 */
    public void clearLoginFail(String username, String ip) {
        redis.getAtomicLong(AdminRedisKeys.loginFail(prefix(), username, ip)).delete();
    }

    /**
     * 读取权限缓存。没有键时返回空，调用方再查数据库。
     */
    public Set<String> cachedPermissions(long userId, long version) {
        String raw = redis.<String>getBucket(AdminRedisKeys.permission(prefix(), userId) + ":db:" + version).get();
        // 没有键是未缓存，调用方再查库。不能当成没有任何权限。
        if (raw == null) {
            return null;
        }
        // 空串是已经缓存的空权限，避免没有菜单的账号每次都打库。
        if (raw.isBlank()) {
            return Set.of();
        }
        return Set.of(raw.split(","));
    }

    public void storePermissions(long userId, long version, Set<String> codes) {
        String raw = String.join(",", codes);
        redis.<String>getBucket(AdminRedisKeys.permission(prefix(), userId) + ":db:" + version).set(raw, PERMISSION_TTL);
    }

    private String prefix() {
        return AdminRedisKeys.requirePrefix(properties.getSecurity().getToken().getAdminRedisKeyPrefix());
    }

    /**
     * Token 对应的账号。
     *
     *
     * @author scx
     * @param userId 后台账号主键
     * @param authVersion 签发时的登录版本
     * @param tokenHash Token 的 SHA-256
     */
    public record Principal(
            /** 后台账号主键。 */
            long userId,
            /** Token 的 SHA-256。 */
            String tokenHash,
            /** 签发时的登录版本。 */
            long authVersion
    ) {
        /** 密码修改和停用后立即拒绝旧版本，包括停用后又重新启用的账号。 */
        public void requireVersion(long current) {
            if (authVersion != current) {
                throw new BizException(ErrorCode.ACCESS_TOKEN_INVALID_OR_EXPIRED);
            }
        }
    }
}
