package com.voice.admin.module.config.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 图片人工复审。一次可以处理多条机器初审已经通过的记录。
 *
 * @author scx
 */
@Data
@Schema(description = "图片人工复审")
public class AdminMediaReviewDecision {
    /** 审核记录主键。 */
    @NotEmpty
    @Size(max = 100)
    @Schema(description = "审核记录主键，1到100个")
    private List<Long> ids;
    /** true 通过，false 拒绝。同一批使用同一个结论。 */
    @NotNull
    @Schema(description = "true通过，false拒绝")
    private Boolean passed;
    /** 审核说明，可空。 */
    @Size(max = 128)
    @Schema(description = "审核说明，可空")
    private String message;
}
