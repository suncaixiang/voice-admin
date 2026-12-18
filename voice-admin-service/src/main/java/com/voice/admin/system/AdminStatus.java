package com.voice.admin.system;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;

/**
 * 后台账号、角色、菜单的启用状态。
 *
 * @author scx
 */
public enum AdminStatus {
    /** 启用。停用后权限不再生效。 */
    ENABLED,
    /** 停用。 */
    DISABLED;

    /**
     * Mapper 注解要用编译期常量，取值与 {@link #ENABLED} 的名字相同。
     */
    public static final String ENABLED_CODE = "ENABLED";

    static {
        // Mapper 注解只能写常量。和枚举名不一致时启动失败，避免 SQL 和代码各认一套。
        if (!ENABLED.name().equals(ENABLED_CODE)) {
            throw new ExceptionInInitializerError("启用状态常量必须等于枚举名");
        }
    }

    /**
     * 是否为这个状态。
     *
     * @param value 库存的状态名
     * @return 相同则为 true
     */
    public boolean matches(String value) {
        return name().equals(value);
    }

    /**
     * 按名称解析。不是启用或停用时拒绝。
     *
     * @param raw 提交的状态
     * @return 状态
     */
    public static AdminStatus require(String raw) {
        // 空值不是枚举名。直接拒绝，避免 valueOf 抛成服务器错误。
        if (raw == null || raw.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "状态不正确");
        }
        try {
            return valueOf(raw.strip());
        } catch (IllegalArgumentException ex) {
            // 启用、停用以外的名字按参数错误，不把枚举异常抛给前端。
            throw new BizException(ErrorCode.BAD_REQUEST, "状态不正确");
        }
    }
}
