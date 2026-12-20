package com.voice.admin.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voice.admin.module.system.model.request.AdminUserPageQuery;
import com.voice.admin.module.system.model.request.AdminUserSaveDTO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminPasswords;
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
import com.voice.admin.system.dataobject.SysRoleDO;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.admin.system.model.SysUserPageQuery;
import com.voice.admin.system.service.AdminUserService;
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
 * 后台账号。
 *
 * @author scx
 */
@Service
public class AdminUserServiceImpl implements AdminUserService {
    /** 后台权限写入与版本失效共用事务。 */
    @Resource
    private ProtectedAdminPolicy policy;
    /** 授权与权限版本在同一事务内提交。 */
    @Resource
    private PermissionCacheInvalidator invalidator;
    /** 后台账号表。 */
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
    /** 密码哈希。 */
    @Resource
    private AdminPasswords passwords;
    /** 口令计算完成后才启动运营库事务。 */
    @Resource(name = "transactionManager")
    private org.springframework.transaction.PlatformTransactionManager transactionManager;

    @Override
    public OffsetPage<AdminUserVO> page(AdminUserPageQuery query) {
        int pageNo = PageQuery.page(query.getPage());
        int pageSize = PageQuery.size(query.getSize());
        SysUserPageQuery condition = query.clone(SysUserPageQuery.class);
        // 账号和姓名去掉 LIKE 通配符。空状态不进条件，避免把空串当成精确匹配。
        condition.setUsername(Texts.like(query.getUsername()));
        condition.setDisplayName(Texts.like(query.getDisplayName()));
        condition.setStatus(Texts.blankToNull(query.getStatus()));
        Page<SysUserDO> result = users.page(new Page<>(pageNo, pageSize), condition);
        // 空页跳过 IN 查询，其他页面只查一次绑定关系。
        List<Long> ids = result.getRecords().stream().map(SysUserDO::getId).toList();
        java.util.Map<Long, List<SysRoleDO>> grouped = ids.isEmpty() ? java.util.Map.of()
                : roles.listByUsers(ids).stream().collect(java.util.stream.Collectors.groupingBy(SysRoleDO::getBoundUserId));
        List<AdminUserVO> views = result.getRecords().stream()
                .map(user -> AdminViews.user(user, grouped.getOrDefault(user.getId(), List.of())))
                .toList();
        return new OffsetPage<>(views, result.getTotal(), pageNo, pageSize);
    }

    @Override
    public SysUserDO get(long id) {
        return require(id);
    }

    @Override
    public AdminUserVO detail(long id) {
        return AdminViews.user(require(id), roles.listByUser(id));
    }

    @Override
    public List<AdminRoleVO> roles(long id) {
        require(id);
        return roles.listByUser(id).stream().map(AdminViews::role).toList();
    }

    @Override
    @Transactional
    public long create(AdminUserSaveDTO request, AdminOperator operator) {
        String login = username(request.getUsername());
        password(request.getPassword());
        // 登录名在未删除账号里唯一。已删除的名字可以再用，因为唯一键带删除标记。
        if (users.getByUsername(login) != null) {
            throw new BizException(ErrorCode.CONFLICT, "登录账号已存在");
        }
        SysUserDO user = new SysUserDO();
        user.setUsername(login);
        user.setPasswordHash(passwords.hash(request.getPassword()));
        user.setDisplayName(name(request.getDisplayName()));
        user.setStatus(AdminStatus.ENABLED.name());
        user.setRemark(remark(request.getRemark()));
        // 新建不强制改密。只有重置之后才要求下次登录先改。
        user.setMustChangePassword(0);
        user.setCreatedBy(operator.getUserId());
        user.setUpdatedBy(operator.getUserId());
        user.setDeleted(0L);
        users.insert(user);
        AdminAudit.set(String.valueOf(user.getId()), null, user.getUsername());
        return user.getId();
    }

    @Override
    @Transactional
    public void update(long id, AdminUserSaveDTO request, AdminOperator operator) {
        policy.lock();
        SysUserDO user = require(id);
        // 普通管理员不能改受保护账号的姓名和备注。
        AdminRules.protectedTarget(operator.isProtectedAdmin(), protectedAccount(id));
        AdminAudit.set(String.valueOf(id), user.getDisplayName(), name(request.getDisplayName()));
        user.setDisplayName(name(request.getDisplayName()));
        user.setRemark(remark(request.getRemark()));
        user.setUpdatedBy(operator.getUserId());
        users.updateById(user);
    }

    @Override
    @Transactional
    public void changeStatus(long id, String status, AdminOperator operator) {
        policy.lock();
        SysUserDO user = require(id);
        // 启停只能动其他账号。停用自己会把当前会话作废。
        AdminRules.otherAccount(operator.getUserId(), id);
        AdminRules.protectedTarget(operator.isProtectedAdmin(), protectedAccount(id));
        String next = status(status);
        AdminAudit.set(String.valueOf(id), user.getStatus(), next);
        user.setStatus(next);
        user.setUpdatedBy(operator.getUserId());
        users.updateById(user);
        // 停用后 2 小时 Token 仍可用，必须马上作废全部会话。
        if (AdminStatus.DISABLED.matches(next)) {
            policy.verifyRemaining();
            users.revoke(id);
        }
    }

    @Override
    @Transactional
    public void delete(long id, AdminOperator operator) {
        policy.lock();
        SysUserDO user = require(id);
        // 删除自己会把当前会话一起作废，操作者出不去。
        AdminRules.otherAccount(operator.getUserId(), id);
        // 普通管理员不能删除受保护账号。
        AdminRules.protectedTarget(operator.isProtectedAdmin(), protectedAccount(id));
        AdminAudit.set(String.valueOf(id), user.getUsername(), null);
        users.markDeleted(id, operator.getUserId());
        links.deleteUserRoles(id);
        policy.verifyRemaining();
        // 删除后 Token 和权限缓存都要失效，不能等 2 小时过期。
        users.revoke(id);
    }

    @Override
    @Transactional
    public void assignRoles(long id, List<Long> roleIds, AdminOperator operator) {
        policy.lock();
        require(id);
        AdminRules.protectedTarget(operator.isProtectedAdmin(), protectedAccount(id));
        // 没传角色按清空。重复的只保留一次，避免账号角色唯一键冲突。
        List<Long> ids = roleIds == null ? List.of() : roleIds.stream().distinct().toList();
        List<SysRoleDO> selected = ids.isEmpty() ? List.of() : roles.listByIds(ids);
        // 少了说明有主键不存在或已删除。不能只授其中一部分。
        if (selected.size() != ids.size()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "角色不存在");
        }
        Set<String> granting = new HashSet<>();
        for (SysRoleDO role : selected) {
            // 普通管理员不能把受保护角色授出去，否则等于造出新的超级管理员。
            if (role.getProtectedRole() != null && role.getProtectedRole() == 1 && !operator.isProtectedAdmin()) {
                throw new BizException(ErrorCode.FORBIDDEN, "不能分配受保护角色");
            }
        }
        // 一次读取全部启用菜单，避免按角色循环查库。
        if (!ids.isEmpty()) {
            granting.addAll(menus.enabledCodes(ids));
        }
        AdminRules.subset(operator.getPermissions(), granting, operator.isProtectedAdmin());
        List<Long> previous = links.listRoleIds(id);
        AdminAudit.set(String.valueOf(id), String.valueOf(previous), String.valueOf(ids));
        // 完成授权校验和审计后再判重，提交顺序变化无需重写关联或增加权限版本。
        if (Set.copyOf(previous).equals(Set.copyOf(ids))) {
            return;
        }
        links.deleteUserRoles(id);
        for (int start = 0; start < ids.size(); start += 500) {
            links.insertUserRoles(id, ids.subList(start, Math.min(start + 500, ids.size())));
        }
        policy.verifyRemaining();
        // 角色变了，60 秒权限缓存不能继续放行旧权限。
        invalidator.invalidate(List.of(id));
    }

    /** 先预检保护规则，摘要计算期间不占用策略锁和数据库连接。 */
    @Override
    public void resetPassword(long id, String password, AdminOperator operator) {
        var target = require(id);
        long operatorId = operator.getUserId();
        var actor = operatorId == id ? target : require(operatorId);
        AdminRules.protectedTarget(operator.isProtectedAdmin(), protectedAccount(id));
        password(password);
        String hash = passwords.hash(password);
        new org.springframework.transaction.support.TransactionTemplate(transactionManager).executeWithoutResult(tx -> {
            policy.lock();
            requireCurrentOperator(actor);
            // 角色和菜单可能在口令计算期间被调整，必须使用锁内的实际授权。
            boolean admin = enabledProtected(operatorId);
            if (!admin && !menus.listPermissionCodes(operatorId).contains("system:user:reset-password")) {
                throw new BizException(ErrorCode.FORBIDDEN);
            }
            AdminRules.protectedTarget(admin, protectedAccount(id));
            // 更新行数同时复核目标未删除和认证版本未变化。
            if (users.changeCredential(id, target.getAuthVersion(), hash, 1, operatorId) != 1) {
                throw new BizException(ErrorCode.CONFLICT);
            }
        });
        AdminAudit.set(String.valueOf(id), null, "password reset");
    }

    /** 本人改密必须验证原口令，旧校验结果不能覆盖并发重置。 */
    @Override
    public void changePassword(long userId, String oldPassword, String newPassword) {
        SysUserDO user = require(userId);
        if (!passwords.matches(oldPassword, user.getPasswordHash())) {
            throw new BizException(ErrorCode.AUTH_FAILED, "原密码不正确");
        }
        password(newPassword);
        String hash = passwords.hash(newPassword);
        new org.springframework.transaction.support.TransactionTemplate(transactionManager).executeWithoutResult(tx -> {
            policy.lock();
            requireCurrentOperator(user);
            if (users.changeCredential(userId, user.getAuthVersion(), hash, 0, userId) != 1) {
                throw new BizException(ErrorCode.CONFLICT);
            }
        });
        AdminAudit.set(String.valueOf(userId), null, "password changed");
    }

    /** 登录人被停用、凭证撤销或已改密时，禁止沿用计算前的权限。 */
    private void requireCurrentOperator(SysUserDO previous) {
        SysUserDO current = require(previous.getId());
        if (!AdminStatus.ENABLED.matches(current.getStatus()) || current.getAuthVersion() != previous.getAuthVersion()
                || !java.util.Objects.equals(current.getPasswordHash(), previous.getPasswordHash())) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
    }

    @Override
    public boolean protectedAccount(long userId) {
        return users.countProtectedRoles(userId) > 0;
    }

    @Override
    public boolean enabledProtected(long userId) {
        return users.countEnabledProtectedRoles(userId) > 0;
    }

    private SysUserDO require(long id) {
        SysUserDO user = users.selectById(id);
        // 软删仍占主键。已删除账号不能再改密、分配角色。
        if (user == null || user.getDeleted() == null || user.getDeleted() != 0L) {
            throw new BizException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        return user;
    }

    private static String username(String username) {
        // 登录名会进 Token 和失败计数的键。限制字符集，避免空格把同一账号拆开。
        if (username == null || !username.matches("[A-Za-z0-9_]{4,64}")) {
            throw new BizException(ErrorCode.BAD_REQUEST, "登录账号需要4到64位字母、数字或下划线");
        }
        return username;
    }

    private static void password(String password) {
        // 过短容易被撞。过长没有业务需要，和改密、重置用同一套长度。
        if (password == null || password.length() < 8 || password.length() > 64) {
            throw new BizException(ErrorCode.BAD_REQUEST, "密码需要8到64位");
        }
    }

    private static String name(String displayName) {
        // 姓名会进账号列表。空的没法显示，超长会超出列宽。
        if (displayName == null || displayName.isBlank() || displayName.strip().length() > 64) {
            throw new BizException(ErrorCode.BAD_REQUEST, "姓名需要1到64个字符");
        }
        return displayName.strip();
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

    private static String status(String status) {
        return AdminStatus.require(status).name();
    }

}
