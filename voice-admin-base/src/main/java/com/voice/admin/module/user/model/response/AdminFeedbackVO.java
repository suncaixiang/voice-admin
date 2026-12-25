package com.voice.admin.module.user.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import lombok.ToString;

/**
 * 仅供有反馈查看权限的运营人员使用。
 *
 * @author scx
 */
@Data
@ToString(onlyExplicitlyIncluded = true)
@Schema(description = "用户反馈")
public class AdminFeedbackVO {
    /** 反馈记录编号。 */
    private Long id;
    /** 提交人 8 位用户号，未登录提交时为空。 */
    private String userId;
    /** 问题类型代码。 */
    private String issueType;
    /** 用户填写的问题描述。 */
    private String description;
    /** 选填的 WhatsApp 号码，按字符串保存。 */
    private String whatsapp;
    /** 提交时的 App 版本。 */
    private String appVersion;
    /** 提交时的客户端平台，IOS 或 ANDROID。 */
    private String platform;
    /** 提交时的手机机型。 */
    private String deviceModel;
    /** 提交时的操作系统版本。 */
    private String osVersion;
    /** 提交时的客户端语言标签。 */
    private String language;
    /** 提交时间，UTC+3。 */
    private LocalDateTime created;
    /** 图片和视频的展示地址，按提交顺序排列，纯文字反馈为空数组。 */
    private List<String> urlList;
}
