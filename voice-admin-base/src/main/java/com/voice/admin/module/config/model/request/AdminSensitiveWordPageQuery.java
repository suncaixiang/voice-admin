package com.voice.admin.module.config.model.request;

import com.voice.common.api.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 屏蔽词分页查询。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "屏蔽词分页查询")
public class AdminSensitiveWordPageQuery extends PageParam {
    /** 屏蔽词，模糊匹配。 */
    @Schema(description = "屏蔽词")
    private String word;
    /** ARABIC 阿语，ENGLISH 英语。空表示不限。 */
    @Schema(description = "ARABIC 或 ENGLISH", allowableValues = {"ARABIC", "ENGLISH"})
    private String wordType;
}
