package com.voice.admin.system.service.impl;

import com.voice.admin.auth.AdminSessions;
import com.voice.admin.support.AdminPasswords;
import com.voice.admin.support.ClientAgents;
import com.voice.admin.system.dao.SysLoginLogMapper;
import com.voice.admin.system.dao.SysRoleMapper;
import com.voice.admin.system.dao.SysUserMapper;
import com.voice.admin.system.dataobject.SysLoginLogDO;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.admin.module.auth.model.response.AdminLoginVO;
import com.voice.admin.module.auth.model.response.AdminProfileVO;
import com.voice.admin.system.AdminLogResult;
import com.voice.admin.system.AdminStatus;
import com.voice.admin.system.AdminViews;
import com.voice.admin.system.model.AdminLoginCommand;
import com.voice.admin.system.service.AdminAuthService;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.common.text.AppClock;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 后台登录。
 *
 * @author scx
 */
@Service
public class AdminAuthServiceImpl implements AdminAuthService {
    /** 后台账号表。 */
    @Resource
    private SysUserMapper users;
    /** 后台角色表。 */
    @Resource
    private SysRoleMapper roles;
    /** 登录日志表。 */
    @Resource
    private SysLoginLogMapper loginLogs;
    /** 密码哈希。 */
    @Resource
    private AdminPasswords passwords;
    /** 后台 Token。 */
    @Resource
    private AdminSessions sessions;

    /**
     * 账号或密码不正确时记失败日志，不记录密码本身。
     */
    @Override
    public AdminLoginVO login(AdminLoginCommand command) {
        // 失败计数按去掉空白的账号。不修剪会把同一账号拆成两个窗口。
        String login = command.getUsername() == null ? "" : command.getUsername().strip();
        String ip = command.getIp();
        sessions.checkLoginFail(login, ip);
        SysUserDO user = users.getByUsername(login);
        // 账号不存在和密码错误用同一句，避免被用来探测登录名。失败次数和日志仍然要记。
        if (user == null || !passwords.matches(command.getPassword(), user.getPasswordHash())) {
            sessions.recordLoginFail(login, ip);
            writeLog(user == null ? null : user.getId(), login, ip, command.getUserAgent(), AdminLogResult.FAILURE, "账号或密码不正确");
            throw new BizException(ErrorCode.AUTH_FAILED, "账号或密码不正确");
        }
        // 停用不是密码错误，不计入失败次数。不能签发 Token。
        if (!AdminStatus.ENABLED.matches(user.getStatus())) {
            writeLog(user.getId(), login, ip, command.getUserAgent(), AdminLogResult.FAILURE, "账号已停用");
            throw new BizException(ErrorCode.FORBIDDEN, "账号已停用");
        }
        sessions.clearLoginFail(login, ip);
        String token = issueCurrent(user, ip);
        writeLog(user.getId(), login, ip, command.getUserAgent(), AdminLogResult.SUCCESS, null);
        AdminLoginVO result = new AdminLoginVO();
        result.setTokenType("Bearer");
        result.setToken(token);
        result.setExpiresIn(sessions.tokenTtlSeconds());
        // 重置标记不是 1 就不强制改密。空值按普通登录。
        result.setMustChangePassword(user.getMustChangePassword() != null && user.getMustChangePassword() == 1);
        return result;
    }

    /** 条件记录登录，避免签发和账号状态修改交错时覆盖新资料。 */
    private String issueCurrent(SysUserDO user, String ip) {
        String token = sessions.issue(user.getId(), user.getUsername(), user.getAuthVersion());
        user.setLastLoginAt(AppClock.now());
        user.setLastLoginIp(ip);
        if (users.recordLogin(user) != 1) {
            // 签发过程中发生改密或停用时拒绝返回旧凭证。
            sessions.revokeToken(user.getId(), com.voice.common.security.TokenCodec.hash(token));
            throw new BizException(ErrorCode.ACCESS_TOKEN_INVALID_OR_EXPIRED);
        }
        return token;
    }

    @Override
    public void logout(long userId, String tokenHash) {
        sessions.revokeToken(userId, tokenHash);
    }

    @Override
    public AdminProfileVO load(long userId, boolean protectedAdmin) {
        SysUserDO user = users.selectById(userId);
        // 已删除的行还占主键。Token 对上了也不能当登录有效。
        if (user == null || user.getDeleted() == null || user.getDeleted() != 0L) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return AdminViews.profile(user, roles.listByUser(userId), protectedAdmin);
    }

    private void writeLog(Long userId, String username, String ip, String userAgent, AdminLogResult status, String reason) {
        SysLoginLogDO row = new SysLoginLogDO();
        row.setUserId(userId);
        row.setUsername(username);
        // 登录 IP 列不允许空。拿不到地址时记空串，避免这次日志写不进去。
        row.setLoginIp(ip == null ? "" : ip);
        // 浏览器和系统列最长 128。超长标识截断，避免一条异常标识把日志写失败。
        row.setBrowser(cut(ClientAgents.browser(userAgent), 128));
        row.setOsName(cut(ClientAgents.os(userAgent), 128));
        row.setStatus(status.name());
        row.setFailureReason(reason);
        row.setLoginAt(AppClock.now());
        loginLogs.insert(row);
    }

    private static String cut(String value, int max) {
        // 没有识别结果时记空串，列表里和缺省一样显示。
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
