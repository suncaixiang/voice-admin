package com.voice.admin.module.config.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 修改全局房间设置，默认值由运营配置，创建者不能自行覆盖。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "全局房间设置")
public class AdminRoomSettingSaveDTO extends AbstractObject {
    /** 运营上传的默认房间封面。 */
    @NotBlank
    @Size(max = 128)
    @Schema(description = "ADMIN 场景已上传的默认封面对象键", requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultRoomCoverKey;
    /** 不含房主的管理员人数上限。 */
    @NotNull
    @Min(1)
    @Schema(description = "每间房可任命的管理员人数，正整数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer adminLimit;
    /** 可选的初始上麦方式。 */
    @Pattern(regexp = "FREE|QUEUE")
    @Schema(description = "默认上麦方式，省略保留原值", allowableValues = {"FREE", "QUEUE"})
    private String defaultSeatMode;
    /** 排麦时的批准方式。 */
    @NotBlank
    @Pattern(regexp = "AUTO|MANUAL")
    @Schema(description = "默认排麦模式", allowableValues = {"AUTO", "MANUAL"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String defaultQueueMode;
    /** 房间创建时的麦位数量。 */
    @NotNull
    @Schema(description = "默认麦位数", allowableValues = {"2", "6", "12", "24"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer defaultSeatCount;
}
