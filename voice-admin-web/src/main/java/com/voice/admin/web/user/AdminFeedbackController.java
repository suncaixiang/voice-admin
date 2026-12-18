package com.voice.admin.web.user;

import com.voice.admin.module.user.model.request.AdminFeedbackPageQuery;
import com.voice.admin.module.user.model.response.AdminFeedbackVO;
import com.voice.admin.system.RequirePermission;
import com.voice.admin.user.service.AdminFeedbackService;
import com.voice.admin.module.user.model.response.AdminFeedbackIssueTypeVO;
import com.voice.common.api.ApiResponse;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 运营后台只读查看用户反馈，没有审核、修改或回复入口。
 *
 * @author scx
 */
@Tag(name = "用户反馈")
@RestController
@RequestMapping("/user/feedback")
public class AdminFeedbackController {
    /** 反馈分页和附件预览。 */
    @Resource
    private AdminFeedbackService feedback;

    /** 仅有查看权限的运营账号可查询反馈内容、联系方式和附件列表。 */
    @Operation(summary = "用户反馈列表", description = "按提交时间倒序，可按问题类型筛选。默认每页 20 条，最多 100 条。")
    @RequirePermission("user:feedback:list")
    @PostMapping("/list")
    public ApiResponse<OffsetPage<AdminFeedbackVO>> list(@Valid @RequestBody AdminFeedbackPageQuery query) {
        return ApiResponse.ok(feedback.page(query), RequestIds.current());
    }

    /** 查询反馈问题类型及显示文案。 */
    @Operation(summary = "查询反馈问题类型")
    @RequirePermission("user:feedback:list")
    @PostMapping("/issue-types")
    public ApiResponse<List<AdminFeedbackIssueTypeVO>> issueTypes() {
        return ApiResponse.ok(feedback.issueTypes(), RequestIds.current());
    }
}
