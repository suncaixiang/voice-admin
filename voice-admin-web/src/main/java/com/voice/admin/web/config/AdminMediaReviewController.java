package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminMediaReviewService;
import com.voice.admin.module.config.model.request.AdminMediaReviewDecision;
import com.voice.admin.module.config.model.response.AdminMediaReviewVO;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.RequirePermission;
import com.voice.common.api.ApiResponse;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageParam;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图片人工复审。头像、背景图和动态图都可以进。
 *
 * @author scx
 */
@Tag(name = "图片审核")
@RestController
@RequestMapping("/config/media-reviews")
public class AdminMediaReviewController {
    /** 后台图片审核。 */
    @Resource
    private AdminMediaReviewService reviews;

    /**
     * 分页查询等待人工复审的图片。
     */
    @Operation(summary = "待审图片")
    @RequirePermission("config:media-review:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminMediaReviewVO>> page(@ParameterObject PageParam query) {
        return ApiResponse.ok(reviews.page(query), RequestIds.current());
    }

    /**
     * 批量审核。机器未完成时人工通过也算通过。拒绝时改成默认图。
     */
    @Operation(summary = "图片审核")
    @RequirePermission("config:media-review:decide")
    @AdminOperation(module = "图片审核", type = AdminOperationType.UPDATE, description = "图片审核")
    @PostMapping("/decide")
    public ApiResponse<Void> decide(@Valid @RequestBody AdminMediaReviewDecision request) {
        reviews.decide(request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
