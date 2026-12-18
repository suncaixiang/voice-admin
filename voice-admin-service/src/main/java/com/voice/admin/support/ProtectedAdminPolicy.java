package com.voice.admin.support;

import com.voice.admin.system.dao.SysUserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 串行化后台权限变更，按变更后的有效关联校验管理员数量。
 *
 * @author scx
 */
@Component
public class ProtectedAdminPolicy {
    /** 权限变更互斥行及有效管理员计数。 */
    @Resource
    private SysUserMapper users;

    /** 必须是写事务的第一次业务查询，防止使用等待互斥锁之前的快照。 */
    public void lock() {
        if (users.lockPolicy() == null) {
            throw new IllegalStateException("缺少权限互斥记录");
        }
    }

    /** 变更后无有效管理员时回滚本次操作。 */
    public void verifyRemaining() {
        AdminRules.lastProtected(users.countEnabledProtected());
    }
}
