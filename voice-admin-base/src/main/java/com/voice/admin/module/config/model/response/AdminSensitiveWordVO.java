package com.voice.admin.module.config.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 屏蔽词。
 *
 * @author scx
 */
@Data
@Schema(description = "屏蔽词")
public class AdminSensitiveWordVO {
    /** 主键。 */
    private Long id;
    /** ARABIC 阿语，ENGLISH 英语。 */
    private String wordType;
    /** 屏蔽词。 */
    private String word;
    /** 创建时间。 */
    private LocalDateTime created;
    /** 更新时间。 */
    private LocalDateTime modified;
}
