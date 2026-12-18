package com.voice.admin.module.user.model.response;

import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 运营后台看到的一张动态图。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "动态图片")
public class AdminMomentImageVO extends AbstractObject {
    /** 顺序，从 0 开始。 */
    @Schema(description = "顺序，从0开始")
    private Integer sort;
    /** 库存对象键。待审或拒绝位是默认动态图。 */
    @Schema(description = "展示用对象键。待审或拒绝时是默认动态图")
    private String objectKey;
    /** 展示地址。 */
    @Schema(description = "展示地址")
    private String url;
    /** PENDING、PASSED、REJECTED。 */
    @Schema(description = "PENDING待审，PASSED通过，REJECTED拒绝")
    private String status;
}
