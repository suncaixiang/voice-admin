package com.voice.admin.support;

/**
 * 一次操作的修改前后数据。切面在事务结束后读取。
 *
 * @author scx
 */
public final class AdminAudit {
    /** 当前请求留给审计切面的变更快照。 */
    private static final ThreadLocal<Snapshot> CURRENT = new ThreadLocal<>();

    private AdminAudit() {
    }

    /** 保存业务已脱敏的变更摘要，供切面记录。 */
    public static void set(String targetId, String beforeData, String afterData) {
        CURRENT.set(new Snapshot(targetId, beforeData, afterData));
    }

    /** 读取后立即清理，避免线程复用时串入下次操作。 */
    public static Snapshot take() {
        Snapshot snapshot = CURRENT.get();
        CURRENT.remove();
        return snapshot;
    }

    /**
     * 操作目标及变更前后的审计摘要。
     *
     * @author scx
     */
    public record Snapshot(
            /** 操作对象 ID。 */
            String targetId,
            /** 修改前数据。 */
            String beforeData,
            /** 修改后数据。 */
            String afterData
    ) {
    }
}
