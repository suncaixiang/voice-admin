package com.voice.admin.module.config.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 全量修改用户设置，四项上限和五个默认图对象键均必填。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "全量修改用户设置，九个字段均必填")
public class AdminUserSettingSaveDTO extends AbstractObject {
    /** 同一设备允许注册的普通用户数量。 */
    @NotNull(message = "同一设备注册上限不能为空")
    @Min(value = 1, message = "同一设备注册上限至少为 1")
    @Schema(description = "同一设备注册上限，至少为 1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer deviceRegisterLimit;
    /** 同一 IP 允许注册的普通用户数量。 */
    @NotNull(message = "同一 IP 注册上限不能为空")
    @Min(value = 1, message = "同一 IP 注册上限至少为 1")
    @Schema(description = "同一 IP 注册上限，至少为 1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ipRegisterLimit;
    /** 默认背景图对象键。 */
    @NotBlank(message = "默认背景图对象键不能为空")
    @Size(max = 128, message = "默认背景图对象键最长 128 个字符")
    @Schema(description = "默认背景图对象键，上传场景为 ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultBackgroundKey;
    /** 默认动态图对象键。 */
    @NotBlank(message = "默认动态图对象键不能为空")
    @Size(max = 128, message = "默认动态图对象键最长 128 个字符")
    @Schema(description = "默认动态图对象键，上传场景为 ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultMomentKey;
    /** 男生默认头像对象键。 */
    @NotBlank(message = "男生默认头像对象键不能为空")
    @Size(max = 128, message = "男生默认头像对象键最长 128 个字符")
    @Schema(description = "男生默认头像对象键，上传场景为 ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultAvatarMaleKey;
    /** 女生默认头像对象键。 */
    @NotBlank(message = "女生默认头像对象键不能为空")
    @Size(max = 128, message = "女生默认头像对象键最长 128 个字符")
    @Schema(description = "女生默认头像对象键，上传场景为 ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultAvatarFemaleKey;
    /** 不愿透露性别时的默认头像对象键。 */
    @NotBlank(message = "不愿透露性别时的默认头像对象键不能为空")
    @Size(max = 128, message = "不愿透露性别时的默认头像对象键最长 128 个字符")
    @Schema(description = "不愿透露性别时的默认头像对象键，上传场景为 ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultAvatarUndisclosedKey;
    /** 普通账号最多关注人数。 */
    @NotNull(message = "普通账号关注上限不能为空")
    @Min(value = 1, message = "普通账号关注上限至少为 1")
    @Schema(description = "普通账号关注上限，至少为 1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer followingLimit;
    /** 普通账号最多好友人数。 */
    @NotNull(message = "普通账号好友上限不能为空")
    @Min(value = 1, message = "普通账号好友上限至少为 1")
    @Schema(description = "普通账号好友上限，至少为 1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer friendLimit;
}
