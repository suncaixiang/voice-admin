package com.voice.admin.module.config.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户设置。全表只有一行。
 *
 * @author scx
 */
@Data
@Schema(description = "用户设置")
public class AdminUserSettingVO {
    /** 固定为 1。 */
    private Long id;
    /** 同一设备允许注册的普通用户数量。 */
    private Integer deviceRegisterLimit;
    /** 同一 IP 允许注册的普通用户数量。 */
    private Integer ipRegisterLimit;
    /** 默认背景图对象键。 */
    private String defaultBackgroundKey;
    /** 默认背景图公开地址。由对象键现算，不入库。 */
    private String defaultBackgroundUrl;
    /** 默认动态图对象键。 */
    private String defaultMomentKey;
    /** 默认动态图公开地址。由对象键现算，不入库。 */
    private String defaultMomentUrl;
    /** 男生默认头像对象键。 */
    private String defaultAvatarMaleKey;
    /** 男生默认头像公开地址。由对象键现算，不入库。 */
    private String defaultAvatarMaleUrl;
    /** 女生默认头像对象键。 */
    private String defaultAvatarFemaleKey;
    /** 女生默认头像公开地址。由对象键现算，不入库。 */
    private String defaultAvatarFemaleUrl;
    /** 不愿透露性别时的默认头像对象键。 */
    private String defaultAvatarUndisclosedKey;
    /** 不愿透露性别时的默认头像公开地址。由对象键现算，不入库。 */
    private String defaultAvatarUndisclosedUrl;
    /** 普通账号最多关注人数。 */
    private Integer followingLimit;
    /** 普通账号最多好友人数。 */
    private Integer friendLimit;
    /** 创建时间。 */
    private LocalDateTime created;
    /** 更新时间。 */
    private LocalDateTime modified;
}
