package com.voice.admin.module.auth.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台登录结果。
 *
 * @author scx
 */
@Data
@Schema(description = "后台登录结果")
public class AdminLoginVO {
    /** 固定 Bearer。 */
    @Schema(description = "固定 Bearer", example = "Bearer")
    private String tokenType;
    /** 登录 Token。Redis 只保存它的哈希。 */
    @Schema(description = "登录 Token")
    private String token;
    /** 有效秒数。操作成功后会重新计算。 */
    @Schema(description = "有效秒数。操作成功后会重新计算", example = "7200")
    private Long expiresIn;
    /** 为 true 时需要先修改密码。 */
    @Schema(description = "为 true 时需要先修改密码")
    private Boolean mustChangePassword;
}
