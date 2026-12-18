package com.voice.admin.module.config.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营后台房间设置详情，封面回显地址只用于预览。
 *
 * @author scx
 */
@Data
@Schema(description = "房间设置详情")
public class AdminRoomSettingVO {
    /** 运营封面对象键。 */
    private String defaultRoomCoverKey;
    /** 封面公开地址。 */
    private String defaultRoomCoverUrl;
    /** 每间房管理员人数上限，不含房主。 */
    private Integer adminLimit;
    /** 默认上麦方式，FREE 或 QUEUE。 */
    private String defaultSeatMode;
    /** 默认排麦模式，AUTO 或 MANUAL。 */
    private String defaultQueueMode;
    /** 默认麦位数。 */
    private Integer defaultSeatCount;
}
