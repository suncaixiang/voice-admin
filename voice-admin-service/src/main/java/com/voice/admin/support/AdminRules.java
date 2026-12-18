package com.voice.admin.support;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;

import java.util.Collection;
import java.util.Set;

/**
 * 后台账号和授权的边界。受保护角色来自数据，不在业务里写死角色编码。
 *
 * @author scx
 */
public final class AdminRules {
    private AdminRules() {
    }

    /**
     * 停用和删除只能作用于其他账号。
     */
    public static void otherAccount(long operatorId, long targetId) {
        // 停用和删除自己会把当前会话一起作废，操作者出不去。
        if (operatorId == targetId) {
            throw new BizException(ErrorCode.FORBIDDEN, "不能操作自己的账号");
        }
    }

    /**
     * 受保护账号只能由持有受保护角色的人维护。
     */
    public static void protectedTarget(boolean operatorProtected, boolean targetProtected) {
        // 受保护角色来自数据。没有这份角色的人不能改超级管理员。
        if (targetProtected && !operatorProtected) {
            throw new BizException(ErrorCode.FORBIDDEN, "不能操作受保护的管理员");
        }
    }

    /**
     * 分配出去的权限必须落在操作者已有权限里。受保护操作者可以分配全部权限。
     */
    public static void subset(Set<String> owned, Collection<String> granting, boolean operatorProtected) {
        // 受保护操作者可以分配全部权限，不受自己会话里那份权限并集限制。
        if (operatorProtected) {
            return;
        }
        // 普通管理员只能转授自己已经拥有的权限，避免越权扩权。
        if (!owned.containsAll(granting)) {
            throw new BizException(ErrorCode.FORBIDDEN, "超出可分配的权限");
        }
    }

    /**
     * 系统至少保留一个启用中的受保护管理员。
     */
    public static void lastProtected(int remaining) {
        // 再停用或删除就会没有任何启用中的受保护管理员。
        if (remaining < 1) {
            throw new BizException(ErrorCode.FORBIDDEN, "至少保留一个启用的超级管理员");
        }
    }

    /**
     * 父级链回到自己就是成环。parentOf 返回 0 表示到了根。
     */
    public static boolean cycles(long id, long parentId, java.util.function.LongUnaryOperator parentOf) {
        long cursor = parentId;
        for (int i = 0; i < 32; i++) {
            // 父级链走到根还没遇到自己，说明没有成环。
            if (cursor == 0) {
                return false;
            }
            // 上级链回到当前菜单，保存后树会断不掉。
            if (cursor == id) {
                return true;
            }
            cursor = parentOf.applyAsLong(cursor);
        }
        // 层级过深或父级数据坏了，继续查没有意义，按成环拒绝。
        return true;
    }
}
