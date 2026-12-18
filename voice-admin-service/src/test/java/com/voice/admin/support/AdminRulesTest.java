package com.voice.admin.support;

import com.voice.admin.system.dao.SysUserMapper;
import com.voice.common.error.BizException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证角色授权、管理员保护和权限失效规则。
 *
 * @author scx
 */
class AdminRulesTest {
    @Test
    void cannotOperateSelf() {
        assertThrows(BizException.class, () -> AdminRules.otherAccount(1, 1));
    }

    @Test
    void protectedAccountNeedsProtectedOperator() {
        assertThrows(BizException.class, () -> AdminRules.protectedTarget(false, true));
        AdminRules.protectedTarget(true, true);
    }

    @Test
    void grantMustStayInsideOwnedPermissions() {
        assertThrows(BizException.class, () -> AdminRules.subset(Set.of("system:user:list"), List.of("system:user:delete"), false));
        AdminRules.subset(Set.of("system:user:list"), List.of("system:user:list"), false);
        AdminRules.subset(Set.of(), List.of("system:user:delete"), true);
    }

    @Test
    void keepsOneEnabledProtectedAdmin() {
        assertThrows(BizException.class, () -> AdminRules.lastProtected(0));
        AdminRules.lastProtected(2);
        AdminRules.lastProtected(1);
    }

    /** 共享角色停用后按实际剩余人数校验，不能用变更前人数推算。 */
    @Test
    void verifiesRemainingAccounts() {
        var users = Mockito.mock(SysUserMapper.class);
        var policy = new ProtectedAdminPolicy();
        ReflectionTestUtils.setField(policy, "users", users);
        Mockito.when(users.lockPolicy()).thenReturn(1);
        Mockito.when(users.countEnabledProtected()).thenReturn(0, 1);
        policy.lock();
        assertThrows(BizException.class, policy::verifyRemaining);
        policy.verifyRemaining();
    }

    /** 失效批次去重，空输入不查库，超过 500 个账号时分批更新。 */
    @Test
    void deduplicatesAndBatchesInvalidation() {
        var users = Mockito.mock(SysUserMapper.class);
        var invalidator = new PermissionCacheInvalidator();
        ReflectionTestUtils.setField(invalidator, "users", users);
        invalidator.invalidate(List.of());
        Mockito.verifyNoInteractions(users);
        var ids = LongStream.rangeClosed(1, 501).boxed().toList();
        invalidator.invalidate(ids);
        Mockito.verify(users).invalidate(ids.subList(0, 500));
        Mockito.verify(users).invalidate(List.of(501L));
        invalidator.invalidate(List.of(3L, 1L, 3L));
        Mockito.verify(users).invalidate(List.of(1L, 3L));
    }

    @Test
    void detectsMenuCycle() {
        Map<Long, Long> parents = Map.of(2L, 3L, 3L, 1L);
        assertTrue(AdminRules.cycles(1, 2, id -> parents.getOrDefault(id, 0L)));
        assertFalse(AdminRules.cycles(1, 0, id -> 0));
    }
}
