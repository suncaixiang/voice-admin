package com.voice.admin.module.user.model.request;

import com.voice.common.api.PageParam;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台举报列表仅按举报人和原因筛选。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminReportPageQuery extends PageParam {
    /** 举报人用户号，保留前导零。 */
    @Pattern(regexp = "|[0-9]{8}", message = "举报人用户号不正确")
    private String reporterUserId;
    /** 举报原因编码。 */
    private String reasonType;
}
