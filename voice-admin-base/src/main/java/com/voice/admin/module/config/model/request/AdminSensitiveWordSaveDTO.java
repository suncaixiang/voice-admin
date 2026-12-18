package com.voice.admin.module.config.model.request;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 新建或编辑屏蔽词。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "新建或编辑屏蔽词")
public class AdminSensitiveWordSaveDTO extends AbstractObject {
    /** ARABIC 阿语，ENGLISH 英语。只给后台区分，匹配时两类一起查。 */
    @NotBlank
    @Schema(description = "ARABIC 或 ENGLISH", allowableValues = {"ARABIC", "ENGLISH"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String wordType;
    /** 屏蔽词原文。匹配时不区分大小写。 */
    @NotBlank
    @Size(max = 128)
    @Schema(description = "屏蔽词，最长 128 个字符", requiredMode = Schema.RequiredMode.REQUIRED)
    private String word;
}
