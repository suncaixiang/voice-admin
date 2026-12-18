package com.voice.admin.system;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;

/**
 * 菜单类型。目录和页面出现在侧边栏，按钮只用于权限。
 *
 * @author scx
 */
public enum AdminMenuType {
    /** 目录。 */
    DIRECTORY,
    /** 页面。 */
    MENU,
    /** 按钮。必须有权限标识。 */
    BUTTON;

    /**
     * Mapper 注解要用编译期常量，取值与 {@link #DIRECTORY} 的名字相同。
     */
    public static final String DIRECTORY_CODE = "DIRECTORY";
    /**
     * Mapper 注解要用编译期常量，取值与 {@link #MENU} 的名字相同。
     */
    public static final String MENU_CODE = "MENU";

    static {
        // Mapper 注解只能写常量。和枚举名不一致时启动失败，避免 SQL 和代码各认一套。
        if (!DIRECTORY.name().equals(DIRECTORY_CODE) || !MENU.name().equals(MENU_CODE)) {
            throw new ExceptionInInitializerError("菜单类型常量必须等于枚举名");
        }
    }

    /**
     * 是否为这个类型。
     *
     * @param value 库存的类型名
     * @return 相同则为 true
     */
    public boolean matches(String value) {
        return name().equals(value);
    }

    /**
     * 按名称解析。不是目录、页面或按钮时拒绝。
     *
     * @param raw 提交的类型
     * @return 类型
     */
    public static AdminMenuType require(String raw) {
        // 空值不是枚举名。直接拒绝，避免 valueOf 抛成服务器错误。
        if (raw == null || raw.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "菜单类型不正确");
        }
        try {
            return valueOf(raw.strip());
        } catch (IllegalArgumentException ex) {
            // 目录、页面、按钮以外的名字按参数错误，不把枚举异常抛给前端。
            throw new BizException(ErrorCode.BAD_REQUEST, "菜单类型不正确");
        }
    }
}
