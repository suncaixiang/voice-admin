package com.voice.admin.module.user.model.response;

/**
 * 问题反馈类型选项。
 *
 * @param issueType 提交和筛选使用的代码
 * @param label 客户端显示的文案
 * @author scx
 */
public record AdminFeedbackIssueTypeVO(String issueType, String label) {
}
