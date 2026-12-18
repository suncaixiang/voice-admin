package com.voice.admin.system;

import com.voice.admin.module.auth.model.response.AdminProfileVO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.system.dataobject.SysMenuDO;
import com.voice.admin.system.dataobject.SysRoleDO;
import com.voice.admin.system.dataobject.SysUserDO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 数据库对象转成接口响应。
 *
 * @author scx
 */
public final class AdminViews {
    private AdminViews() {
    }

    /** 将数据库保护标记转换为布尔值，未设置时按普通角色展示。 */
    public static AdminRoleVO role(SysRoleDO role) {
        AdminRoleVO view = role.clone(AdminRoleVO.class);
        // 受保护是 0/1。不是 1 的，包括空值，都不能当成超级管理员。
        view.setProtectedRole(role.getProtectedRole() != null && role.getProtectedRole() == 1);
        return view;
    }

    /** 只输出后台列表允许查看的账号字段，排除密码摘要并附上角色。 */
    public static AdminUserVO user(SysUserDO user, List<SysRoleDO> roles) {
        AdminUserVO view = new AdminUserVO();
        view.setId(user.getId());
        view.setUsername(user.getUsername());
        view.setDisplayName(user.getDisplayName());
        view.setStatus(user.getStatus());
        view.setRemark(user.getRemark());
        view.setLastLoginAt(user.getLastLoginAt());
        view.setLastLoginIp(user.getLastLoginIp());
        // 重置标记不是 1 就不强制改密。空值按还没被重置。
        view.setMustChangePassword(user.getMustChangePassword() != null && user.getMustChangePassword() == 1);
        view.setCreated(user.getCreated());
        view.setRoles(roles.stream().map(AdminViews::role).toList());
        return view;
    }

    /** 组装当前操作员资料，受保护状态取自已校验的角色集合。 */
    public static AdminProfileVO profile(SysUserDO user, List<SysRoleDO> roles, boolean protectedAdmin) {
        AdminProfileVO view = new AdminProfileVO();
        view.setId(user.getId());
        view.setUsername(user.getUsername());
        view.setDisplayName(user.getDisplayName());
        view.setStatus(user.getStatus());
        // 重置标记不是 1 就不强制改密。空值按还没被重置。
        view.setMustChangePassword(user.getMustChangePassword() != null && user.getMustChangePassword() == 1);
        view.setProtectedAdmin(protectedAdmin);
        view.setRoles(roles.stream().map(AdminViews::role).toList());
        return view;
    }

    /** 菜单字段来自数据库，子级由当前可见范围重新组装。 */
    public static AdminMenuVO menu(SysMenuDO menu, List<AdminMenuVO> children) {
        AdminMenuVO view = menu.clone(AdminMenuVO.class);
        view.setChildren(children);
        return view;
    }

    /**
     * 按父级组装菜单树，同级按排序号。
     */
    public static List<AdminMenuVO> tree(List<SysMenuDO> rows) {
        // 没填排序号按 0，和显式 0 放在一起，再用主键稳住同序号的顺序。
        List<SysMenuDO> sorted = rows.stream()
                .sorted(Comparator.comparing((SysMenuDO row) -> row.getSort() == null ? 0 : row.getSort()).thenComparing(SysMenuDO::getId))
                .toList();
        return children(sorted, 0L);
    }

    private static List<AdminMenuVO> children(List<SysMenuDO> rows, long parentId) {
        List<AdminMenuVO> nodes = new ArrayList<>();
        for (SysMenuDO row : rows) {
            // 父级为空的行挂在根上。库里的根约定是 0。
            long parent = row.getParentId() == null ? 0L : row.getParentId();
            if (parent == parentId) {
                nodes.add(menu(row, children(rows, row.getId())));
            }
        }
        return nodes;
    }

}
