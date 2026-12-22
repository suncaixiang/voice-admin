package com.voice.admin.user.service.impl;

import com.voice.admin.module.user.model.request.AdminReportPageQuery;
import com.voice.admin.module.user.model.request.AdminReportHandleDTO;
import com.voice.admin.module.user.model.response.AdminReportVO;
import com.voice.admin.module.user.model.response.AdminReportDetailVO;
import com.voice.admin.module.user.model.response.AdminReportReasonTypeVO;
import com.voice.common.api.OffsetPage;
import java.util.List;
import com.voice.admin.support.AdminAudit;
import com.voice.admin.support.AdminContext;
import com.voice.admin.user.service.AdminReportService;
import com.voice.common.text.Texts;
import com.voice.user.enums.ReportReasonType;
import com.voice.user.enums.ReportStatus;
import com.voice.user.model.AdminReportQuery;
import com.voice.user.model.command.HandleReportCommand;
import com.voice.user.service.UserReportService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.Arrays;

/**
 * 后台筛选及操作人员绑定，处理记录不包含私聊内容或证据链接。
 *
 * @author scx
 */
@Service
public class AdminReportServiceImpl implements AdminReportService {
    /** 业务库举报记录。 */
    @Resource
    private UserReportService reports;
    /** 后台展示数据。 */
    @Resource
    private AdminReportAssembler assembler;

    @Override
    public List<AdminReportReasonTypeVO> reasonTypes() {
        return Arrays.stream(ReportReasonType.values())
                .map(type -> new AdminReportReasonTypeVO(type.name(), type.getLabel())).toList();
    }

    @Override
    public OffsetPage<AdminReportVO> page(AdminReportPageQuery query) {
        // 继承的页码与每页条数一起复制，空筛选项不参与查询。
        var condition = query.clone(AdminReportQuery.class);
        condition.setReporterUserId(Texts.blankToNull(query.getReporterUserId()));
        String type = Texts.blankToNull(query.getReasonType());
        condition.setReasonType(type == null ? null : ReportReasonType.parse(type));
        var result = reports.page(condition);
        var items = result.items().stream().map(assembler::summary).toList();
        return new OffsetPage<>(items, result.total(), result.page(), result.size());
    }

    @Override
    public AdminReportDetailVO detail(long id) {
        return assembler.detail(reports.detail(id));
    }

    @Override
    public void handle(AdminReportHandleDTO request) {
        var operator = AdminContext.require();
        reports.handle(new HandleReportCommand(request.id(), operator.userId(), Texts.blankToNull(request.remark())));
        // 审计只记录操作目标和状态，内部备注不复制到系统日志。
        AdminAudit.set(request.id().toString(), ReportStatus.PENDING.name(), ReportStatus.COMPLETED.name());
    }
}
