package com.voice.admin.system.service;

import com.voice.admin.module.auth.model.response.AdminLoginVO;
import com.voice.admin.module.auth.model.response.AdminProfileVO;
import com.voice.admin.system.model.AdminLoginCommand;

/**
 * 后台登录。
 *
 * @author scx
 */
public interface AdminAuthService {
    /**
     * 校验账号密码并签发一张 2 小时 Token。
     *
     * @param command 账号、密码、IP 和浏览器
     * @return 凭证类型、Token、有效秒数，以及是否必须先改密码
     */
    AdminLoginVO login(AdminLoginCommand command);

    /**
     * 退出当前 Token。
     */
    void logout(long userId, String tokenHash);

    /**
     * 当前账号和角色。
     *
     * @param userId 账号主键
     * @param protectedAdmin 是否超级管理员
     * @return 当前账号
     */
    AdminProfileVO load(long userId, boolean protectedAdmin);
}
