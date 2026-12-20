package com.voice.admin.system.service.impl;

import com.voice.admin.module.system.model.request.AdminMenuSaveDTO;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminPasswords;
import com.voice.admin.support.ProtectedAdminPolicy;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.dao.SysMenuMapper;
import com.voice.admin.system.dao.SysUserMapper;
import com.voice.admin.system.dataobject.SysMenuDO;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.common.error.BizException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

/**
 * 验证运营策略锁内读取父节点和凭证版本，耗时计算不占用事务连接。
 *
 * @author scx
 */
class AdminWriteConcurrencyTest {
    /** 当前策略互斥行。 */
    private final ProtectedAdminPolicy policy = mock(ProtectedAdminPolicy.class);
    /** 运营库账号。 */
    private final SysUserMapper users = mock(SysUserMapper.class);
    /** 口令处理和策略写入分开验证。 */
    private final AdminPasswords passwords = mock(AdminPasswords.class);
    /** 记录事务开启顺序。 */
    private final PlatformTransactionManager manager = mock(PlatformTransactionManager.class);

    /** 父菜单在拿到锁前已删除时，禁止插入子节点。 */
    @Test
    void parentRemovedBeforeCreation() {
        var service = new AdminMenuServiceImpl();
        var menus = mock(SysMenuMapper.class);
        setField(service, "menus", menus);
        setField(service, "policy", policy);
        var request = new AdminMenuSaveDTO();
        request.setMenuName("child");
        request.setMenuType("MENU");
        request.setParentId(8L);
        assertThrows(BizException.class, () -> service.create(request, new AdminOperator()));
        var order = inOrder(policy, menus);
        order.verify(policy).lock();
        order.verify(menus).selectById(8L);
        verify(menus, never()).insert(any(SysMenuDO.class));
    }

    /** 计算摘要期间凭证被管理员重置时，旧密码的验证结果必须失效。 */
    @Test
    void resetWinsAgainstStalePasswordCheck() {
        var service = service();
        when(users.selectById(1L)).thenReturn(account(1), account(2));
        assertThrows(BizException.class, () -> service.changePassword(1L, "old", "newvalue"));
        var order = inOrder(passwords, manager, policy);
        order.verify(passwords).matches("old", "stored");
        order.verify(passwords).hash("newvalue");
        order.verify(manager).getTransaction(any());
        order.verify(policy).lock();
        verify(users, never()).changeCredential(anyLong(), anyLong(), any(), anyInt(), anyLong());
    }

    /** 同一认证版本才可落库，更新和旧会话失效共用一条 SQL。 */
    @Test
    void currentPasswordChangesOnce() {
        var service = service();
        when(users.selectById(1L)).thenReturn(account(1));
        when(users.changeCredential(1L, 1L, "next", 0, 1L)).thenReturn(1);
        try {
            service.changePassword(1L, "old", "newvalue");
            verify(users).changeCredential(1L, 1L, "next", 0, 1L);
        } finally {
            AdminAudit.take();
        }
    }

    /** 让断言只依赖凭证版本与写入条件。 */
    private AdminUserServiceImpl service() {
        var service = new AdminUserServiceImpl();
        setField(service, "policy", policy);
        setField(service, "users", users);
        setField(service, "passwords", passwords);
        setField(service, "transactionManager", manager);
        when(passwords.matches("old", "stored")).thenReturn(true);
        when(passwords.hash("newvalue")).thenReturn("next");
        return service;
    }

    /** 创建同一账号的指定版本。 */
    private static SysUserDO account(long version) {
        var row = new SysUserDO();
        row.setId(1L);
        row.setDeleted(0L);
        row.setStatus("ENABLED");
        row.setPasswordHash("stored");
        row.setAuthVersion(version);
        return row;
    }
}
