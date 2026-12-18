package com.voice.admin.module.media.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 图片上传结果。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "图片上传结果")
public class AdminMediaObjectVO extends AbstractObject {
    /** 对象键。 */
    @Schema(description = "对象键")
    private String objectKey;
    /** CloudFront 地址。 */
    @Schema(description = "图片地址")
    private String url;
}
