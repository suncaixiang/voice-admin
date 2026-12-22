package com.voice.admin.user.service;

import com.voice.admin.module.user.model.request.AdminReportPageQuery;
import com.voice.admin.module.user.model.request.AdminReportHandleDTO;
import com.voice.admin.module.user.model.response.AdminReportVO;
import com.voice.admin.module.user.model.response.AdminReportDetailVO;
import com.voice.admin.module.user.model.response.AdminReportReasonTypeVO;
import com.voice.common.api.OffsetPage;
import java.util.List;

/**
 * 后台举报管理及身份绑定。
 *
 * @author scx
 */
public interface AdminReportService {
    /** 举报原因选项。 */
    List<AdminReportReasonTypeVO> reasonTypes();

    /** 举报记录分页。 */
    OffsetPage<AdminReportVO> page(AdminReportPageQuery query);

    /** 附件及快照详情。 */
    AdminReportDetailVO detail(long id);

    /** 以后台登录人员身份处理举报。 */
    void handle(AdminReportHandleDTO request);
}
