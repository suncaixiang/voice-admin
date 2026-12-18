package com.voice.admin.system;

/**
 * 登录日志和操作日志的结果。
 *
 * @author scx
 */
public enum AdminLogResult {
    /** 成功。 */
    SUCCESS,
    /** 失败。 */
    FAILURE;

    /**
     * 是否为这个结果。
     *
     * @param value 库存的结果
     * @return 相同则为 true
     */
    public boolean matches(String value) {
        return name().equals(value);
    }
}
