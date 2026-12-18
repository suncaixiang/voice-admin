package com.voice.admin.system;

/**
 * 操作日志里的动作。只用于归类，不参与权限判断。
 *
 * @author scx
 */
public enum AdminOperationType {
    /** 新增。 */
    CREATE,
    /** 修改。 */
    UPDATE,
    /** 删除。 */
    DELETE
}
