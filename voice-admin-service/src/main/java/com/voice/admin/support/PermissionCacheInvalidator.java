package com.voice.admin.support;

import com.voice.admin.system.dao.SysUserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * 在后台授权事务内切换受影响账号的权限缓存版本，旧版本缓存等待过期。
 *
 * @author scx
 */
@Component
public class PermissionCacheInvalidator {
    /** 限制单次更新的参数数量。 */
    private static final int BATCH_SIZE = 500;
    /** 版本与账号权限都存放于后台库。 */
    @Resource
    private SysUserMapper users;

    /** 同一账号只递增一次，数据库异常回滚整笔授权，不依赖逐人 Redis 回调。 */
    public void invalidate(Collection<Long> ids) {
        // 固定账号顺序，避免不同授权批次交叉持锁。空集合不构造 IN 查询。
        var unique = ids.stream().filter(java.util.Objects::nonNull).distinct().sorted().toList();
        for (int start = 0; start < unique.size(); start += BATCH_SIZE) {
            users.invalidate(unique.subList(start, Math.min(start + BATCH_SIZE, unique.size())));
        }
    }
}
