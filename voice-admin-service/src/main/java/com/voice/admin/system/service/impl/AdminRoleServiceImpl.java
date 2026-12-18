package com.voice.admin.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.module.system.model.request.AdminRolePageQuery;
import com.voice.admin.module.system.model.request.AdminRoleSaveDTO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminRules;
import com.voice.admin.support.PermissionCacheInvalidator;
import com.voice.admin.support.ProtectedAdminPolicy;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.AdminStatus;
import com.voice.admin.system.AdminViews;
import com.voice.admin.system.dao.SysLinkMapper;
import com.voice.admin.system.dao.SysMenuMapper;
import com.voice.admin.system.dao.SysRoleMapper;
import com.voice.admin.system.dao.SysUserMapper;
import com.voice.admin.system.dataobject.SysMenuDO;
import com.voice.admin.system.dataobject.SysRoleDO;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.admin.system.service.AdminRoleService;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageQuery;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.common.text.Texts;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 后台角色。
 *
 * @author scx
 */
@Service
public class AdminRoleServiceImpl implements AdminRoleService {
    /** 后台权限写入与版本失效共用事务。 */
    @Resource
    private ProtectedAdminPolicy policy;
    /** 授权与权限版本在同一事务内提交。 */
    @Resource
    private PermissionCacheInvalidator invalidator;
    /** 批量查询角色成员。 */
    @Resource
    private SysUserMapper users;
    /** 后台角色表。 */
    @Resource
    private SysRoleMapper roles;
    /** 菜单表。 */
    @Resource
    private SysMenuMapper menus;
    /** 账号角色、角色菜单关联。 */
    @Resource
    private SysLinkMapper links;

    @Override
    public OffsetPage<AdminRoleVO> page(AdminRolePageQuery query) {
        int pageNo = PageQuery.page(query.getPage());
        int pageSize = PageQuery.size(query.getSize());
        String name = Texts.like(query.getRoleName());
        String code = Texts.like(query.getRoleCode());
        String state = Texts.blankToNull(query.getStatus());
        Page<SysRoleDO> result = roles.page(new Page<>(pageNo, pageSize), name, code, state);
        return new OffsetPage<>(result.getRecords().stream().map(AdminViews::role).toList(), result.getTotal(), pageNo, pageSize);
    }

    @Override
    public AdminRoleVO get(long id) {
        return AdminViews.role(require(id));
    }

    @Override
    public List<AdminMenuVO> permissions(long id) {
        require(id);
        return menus.listByRole(id).stream().map(menu -> AdminViews.menu(menu, List.of())).toList();
    }

    @Override
    public List<AdminUserVO> users(long id) {
        require(id);
        List<Long> ids = links.listUserIdsByRole(id);
        // 没有关联账号时不必再查用户表。
        if (ids.isEmpty()) {
            return List.of();
        }
        // 批量查询后按绑定顺序输出，避免为每个账号单独请求数据库。
        var accounts = users.selectByIds(ids).stream().collect(java.util.stream.Collectors.toMap(
                SysUserDO::getId, java.util.function.Function.identity()));
        return ids.stream()
                .map(accounts::get)
                // 账号软删后关联可能还在。已删除的不出现在角色成员里。
                .filter(user -> user != null && user.getDeleted() != null && user.getDeleted() == 0L)
                .map(user -> AdminViews.user(user, List.of()))
                .toList();
    }

    @Override
    @Transactional
    public long create(AdminRoleSaveDTO request, AdminOperator operator) {
        String code = code(request.getRoleCode());
        // 编码在未删除角色里唯一。已删除的编码可以再用，因为唯一键带删除标记。
        if (roles.getByCode(code) != null) {
            throw new BizException(ErrorCode.CONFLICT, "角色编码已存在");
        }
        SysRoleDO role = new SysRoleDO();
        role.setRoleName(name(request.getRoleName()));
        role.setRoleCode(code);
        role.setStatus(AdminStatus.ENABLED.name());
        // 排序列不允许空。没填时写成 0。
        role.setSort(request.getSort() == null ? 0 : request.getSort());
        role.setRemark(remark(request.getRemark()));
        // 新建角色不能通过接口变成受保护。受保护只来自数据。
        role.setProtectedRole(0);
        role.setCreatedBy(operator.getUserId());
        role.setUpdatedBy(operator.getUserId());
        role.setDeleted(0L);
        roles.insert(role);
        AdminAudit.set(String.valueOf(role.getId()), null, role.getRoleCode());
        return role.getId();
    }

    @Override
    @Transactional
    public void update(long id, AdminRoleSaveDTO request, AdminOperator operator) {
        policy.lock();
        SysRoleDO role = require(id);
        // 受保护角色的名称也不能被普通管理员改。
        guardProtectedRole(role, operator);
        AdminAudit.set(String.valueOf(id), role.getRoleName(), name(request.getRoleName()));
        role.setRoleName(name(request.getRoleName()));
        // 排序列不允许空。没填时写成 0。
        role.setSort(request.getSort() == null ? 0 : request.getSort());
        role.setRemark(remark(request.getRemark()));
        role.setUpdatedBy(operator.getUserId());
        roles.updateById(role);
    }

    @Override
    @Transactional
    public void changeStatus(long id, String status, AdminOperator operator) {
        policy.lock();
        SysRoleDO role = require(id);
        guardProtectedRole(role, operator);
        String next = status(status);
        AdminAudit.set(String.valueOf(id), role.getStatus(), next);
        // 重复启停保留审计，避免无效刷新。
        if (next.equals(role.getStatus())) {
            return;
        }
        role.setStatus(next);
        role.setUpdatedBy(operator.getUserId());
        roles.updateById(role);
        policy.verifyRemaining();
        // 角色启停会改变账号实际权限，60 秒缓存要马上失效。
        invalidator.invalidate(links.listUserIdsByRole(id));
    }

    @Override
    @Transactional
    public void delete(long id, AdminOperator operator) {
        policy.lock();
        SysRoleDO role = require(id);
        guardProtectedRole(role, operator);
        // 还有账号挂着这个角色时删除，那些账号的授权会指向已删除角色。
        if (links.countUsersByRole(id) > 0) {
            throw new BizException(ErrorCode.CONFLICT, "角色下还有账号");
        }
        AdminAudit.set(String.valueOf(id), role.getRoleCode(), null);
        roles.markDeleted(id, operator.getUserId());
        links.deleteRoleMenus(id);
        policy.verifyRemaining();
    }

    @Override
    @Transactional
    public void authorize(long id, List<Long> menuIds, AdminOperator operator) {
        policy.lock();
        SysRoleDO role = require(id);
        guardProtectedRole(role, operator);
        // 重复的菜单只授一次。没传按清空授权，避免唯一键冲突。
        List<Long> ids = menuIds == null ? List.of() : menuIds.stream().distinct().toList();
        Set<String> granting = new HashSet<>();
        if (!ids.isEmpty()) {
            List<SysMenuDO> selected = menus.activeRows(ids);
            if (selected.size() != ids.size()) {
                throw new BizException(ErrorCode.BAD_REQUEST, "菜单不存在");
            }
            for (SysMenuDO menu : selected) {
                if (menu.getPermissionCode() != null && !menu.getPermissionCode().isBlank()) {
                    granting.add(menu.getPermissionCode());
                }
            }
        }
        AdminRules.subset(operator.getPermissions(), granting, operator.isProtectedAdmin());
        List<Long> previous = links.listMenuIds(id);
        AdminAudit.set(String.valueOf(id), String.valueOf(previous), String.valueOf(ids));
        // 完成授权校验和审计后再判重，提交顺序变化无需重写关联或增加权限版本。
        if (Set.copyOf(previous).equals(Set.copyOf(ids))) {
            return;
        }
        links.deleteRoleMenus(id);
        for (int start = 0; start < ids.size(); start += 500) {
            links.insertRoleMenus(id, ids.subList(start, Math.min(start + 500, ids.size())));
        }
        // 授权变了，这个角色下的账号不能继续用旧的权限缓存。
        invalidator.invalidate(links.listUserIdsByRole(id));
    }

    private void guardProtectedRole(SysRoleDO role, AdminOperator operator) {
        // 受保护不是角色编码写死的。没有这份角色的人不能改它。
        if (role.getProtectedRole() != null && role.getProtectedRole() == 1 && !operator.isProtectedAdmin()) {
            throw new BizException(ErrorCode.FORBIDDEN, "不能修改受保护角色");
        }
    }

    private SysRoleDO require(long id) {
        SysRoleDO role = roles.selectById(id);
        // 软删仍占主键。已删除的角色不能再改、再授权。
        if (role == null || role.getDeleted() == null || role.getDeleted() != 0L) {
            throw new BizException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        return role;
    }

    private static String name(String roleName) {
        // 名称会进角色列表。空的没法显示，超长会超出列宽。
        if (roleName == null || roleName.isBlank() || roleName.strip().length() > 64) {
            throw new BizException(ErrorCode.BAD_REQUEST, "角色名称需要1到64个字符");
        }
        return roleName.strip();
    }

    private static String code(String roleCode) {
        // 编码会进唯一键和授权。限制字符集，避免空格和符号拆开同一条角色。
        if (roleCode == null || !roleCode.matches("[A-Z0-9_]{2,64}")) {
            throw new BizException(ErrorCode.BAD_REQUEST, "角色编码需要2到64位大写字母、数字或下划线");
        }
        return roleCode;
    }

    private static String status(String status) {
        return AdminStatus.require(status).name();
    }

    private static String remark(String remark) {
        // 空白备注清成空，列表里不显示一串空格。
        if (remark == null || remark.isBlank()) {
            return null;
        }
        String value = remark.strip();
        // 和列宽一致。超长直接拒绝，不在库里截断后让操作者以为原话保存成功。
        if (value.length() > 255) {
            throw new BizException(ErrorCode.BAD_REQUEST, "备注最长255个字符");
        }
        return value;
    }

}
