package com.voice.admin.system.service;

import com.voice.admin.module.system.model.request.AdminUserPageQuery;
import com.voice.admin.module.system.model.request.AdminUserSaveDTO;
import com.voice.admin.module.system.model.response.AdminRoleVO;
import com.voice.admin.module.system.model.response.AdminUserVO;
import com.voice.admin.system.AdminOperator;
import com.voice.admin.system.dataobject.SysUserDO;
import com.voice.common.api.OffsetPage;

import java.util.List;

/**
 * 后台账号。
 *
 * @author scx
 */
public interface AdminUserService {
    /**
     * 分页查询未删除的账号，带上已绑定的角色。
     *
     * @param query 筛选和分页
     * @return 当前页
     */
    OffsetPage<AdminUserVO> page(AdminUserPageQuery query);

    /**
     * 登录校验使用的账号实体。
     *
     * @param id 账号主键
     * @return 未删除的账号
     */
    SysUserDO get(long id);

    /**
     * 账号详情，包含角色。
     *
     * @param id 账号主键
     * @return 账号
     */
    AdminUserVO detail(long id);

    /**
     * 账号当前绑定的角色。
     *
     * @param id 账号主键
     * @return 角色列表
     */
    List<AdminRoleVO> roles(long id);

    /**
     * 新建账号。密码只以哈希保存。
     *
     * @param request 账号内容
     * @param operator 操作人
     * @return 新账号主键
     */
    long create(AdminUserSaveDTO request, AdminOperator operator);

    /**
     * 修改姓名和备注。
     *
     * @param id 账号主键
     * @param request 账号内容
     * @param operator 操作人
     */
    void update(long id, AdminUserSaveDTO request, AdminOperator operator);

    /**
     * 启用或停用。停用后作废该账号的 Token。
     *
     * @param id 账号主键
     * @param status ENABLED 或 DISABLED
     * @param operator 操作人
     */
    void changeStatus(long id, String status, AdminOperator operator);

    /**
     * 逻辑删除，并把 deleted 写成该行 id。
     *
     * @param id 账号主键
     * @param operator 操作人
     */
    void delete(long id, AdminOperator operator);

    /**
     * 按整组替换角色。只能分配操作人自己已有的权限。
     *
     * @param id 账号主键
     * @param roleIds 角色主键
     * @param operator 操作人
     */
    void assignRoles(long id, List<Long> roleIds, AdminOperator operator);

    /**
     * 重置密码后要求重新登录并修改密码。
     *
     * @param id 账号主键
     * @param password 新密码
     * @param operator 操作人
     */
    void resetPassword(long id, String password, AdminOperator operator);

    /**
     * 当前账号修改自己的密码，并作废全部 Token。
     */
    void changePassword(long userId, String oldPassword, String newPassword);

    /**
     * 该账号是否绑定了受保护角色。
     */
    boolean protectedAccount(long userId);

    /**
     * 该账号是否持有启用中的受保护角色。
     */
    boolean enabledProtected(long userId);
}
