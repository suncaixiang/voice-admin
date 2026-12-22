package com.voice.admin.web.user;

import com.voice.admin.module.user.model.request.AdminReportPageQuery;
import com.voice.admin.module.user.model.request.AdminReportHandleDTO;
import com.voice.admin.module.user.model.response.AdminReportVO;
import com.voice.admin.module.user.model.response.AdminReportDetailVO;
import com.voice.admin.module.user.model.response.AdminReportReasonTypeVO;
import com.voice.common.api.OffsetPage;
import java.util.List;
import com.voice.admin.module.user.model.request.AdminReportDetailQuery;
import com.voice.admin.user.service.AdminReportService;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.RequirePermission;
import com.voice.common.api.ApiResponse;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营后台举报管理，查看与处理分别授权。
 *
 * @author scx
 */
@Tag(name = "举报管理")
@RestController
@RequestMapping("/user/report")
public class AdminReportController {
    /** 处理权限和查询权限分开校验。 */
    @Resource
    private AdminReportService reports;

    /** 查询所有原因，供列表筛选。 */
    @Operation(summary = "举报原因列表")
    @RequirePermission("user:report:list")
    @PostMapping("/reason-types")
    public ApiResponse<List<AdminReportReasonTypeVO>> reasonTypes() {
        return ApiResponse.ok(reports.reasonTypes(), RequestIds.current());
    }

    /** 按举报人和原因筛选并按创建时间正序排列。 */
    @Operation(summary = "举报分页查询")
    @RequirePermission("user:report:list")
    @PostMapping("/list")
    public ApiResponse<OffsetPage<AdminReportVO>> list(@Valid @RequestBody AdminReportPageQuery query) {
        return ApiResponse.ok(reports.page(query), RequestIds.current());
    }

    /** 按主键加载快照和证据附件。 */
    @Operation(summary = "举报详情")
    @RequirePermission("user:report:list")
    @PostMapping("/detail")
    public ApiResponse<AdminReportDetailVO> detail(@Valid @RequestBody AdminReportDetailQuery query) {
        return ApiResponse.ok(reports.detail(query.id()), RequestIds.current());
    }

    /** 完成举报处理，备注仅供内部查看。 */
    @Operation(summary = "处理举报")
    @RequirePermission("user:report:handle")
    @AdminOperation(module = "举报管理", type = AdminOperationType.UPDATE, description = "处理举报")
    @PostMapping("/handle")
    public ApiResponse<Void> handle(@Valid @RequestBody AdminReportHandleDTO request) {
        reports.handle(request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
