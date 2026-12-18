package com.voice.admin.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.module.system.model.request.AdminUserPageQuery;
import com.voice.admin.system.dao.SysRoleMapper;
import com.voice.admin.system.dao.SysUserMapper;
import com.voice.admin.system.dataobject.SysRoleDO;
import com.voice.admin.system.dataobject.SysUserDO;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证后台分页仅批量加载本页角色并隔离不同账号。
 *
 * @author scx
 */
class AdminUserPageTest {
    /** 角色只应归属绑定账号，未绑定的账号返回空列表。 */
    @Test
    void groupsPageRolesInOneQuery() {
        SysUserMapper users = mock(SysUserMapper.class);
        SysRoleMapper roles = mock(SysRoleMapper.class);
        AdminUserServiceImpl service = new AdminUserServiceImpl();
        ReflectionTestUtils.setField(service, "users", users);
        ReflectionTestUtils.setField(service, "roles", roles);
        SysUserDO first = new SysUserDO();
        first.setId(1L);
        SysUserDO second = new SysUserDO();
        second.setId(2L);
        Page<SysUserDO> page = new Page<>(1, 20, 2);
        page.setRecords(List.of(first, second));
        when(users.page(any(), any())).thenReturn(page);
        SysRoleDO role = new SysRoleDO();
        role.setBoundUserId(2L);
        role.setId(10L);
        when(roles.listByUsers(List.of(1L, 2L))).thenReturn(List.of(role));
        var result = service.page(new AdminUserPageQuery());
        assertEquals(0, result.items().getFirst().getRoles().size());
        assertEquals(10L, result.items().getLast().getRoles().getFirst().getId());
        verify(roles).listByUsers(List.of(1L, 2L));
        verify(roles, never()).listByUser(anyLong());
    }
}
