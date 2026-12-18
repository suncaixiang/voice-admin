package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminBannerService;
import com.voice.admin.module.config.model.request.AdminBannerPageQuery;
import com.voice.admin.module.config.model.request.AdminBannerSaveDTO;
import com.voice.admin.module.config.model.response.AdminBannerVO;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.RequirePermission;
import com.voice.common.api.ApiResponse;
import com.voice.common.api.OffsetPage;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Banner 配置。数据在 voice 库，规则在 voice-core-config。不提供删除，停用即可。
 *
 * @author scx
 */
@Tag(name = "Banner 配置")
@RestController
@RequestMapping("/config/banners")
public class AdminBannerController {
    /** 后台 Banner。 */
    @Resource
    private AdminBannerService banners;

    /**
     * 分页查询 Banner。包含未生效和停用的记录，不走客户端缓存。
     */
    @Operation(summary = "Banner 列表")
    @RequirePermission("config:banner:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminBannerVO>> page(@ParameterObject AdminBannerPageQuery query) {
        return ApiResponse.ok(banners.page(query), RequestIds.current());
    }

    /**
     * Banner 详情。
     */
    @Operation(summary = "Banner 详情")
    @RequirePermission("config:banner:list")
    @GetMapping("/{id}/detail")
    public ApiResponse<AdminBannerVO> get(@PathVariable long id) {
        return ApiResponse.ok(banners.get(id), RequestIds.current());
    }

    /**
     * 新增 Banner。
     */
    @Operation(summary = "新增 Banner")
    @RequirePermission("config:banner:create")
    @AdminOperation(module = "Banner 配置", type = AdminOperationType.CREATE, description = "新增 Banner")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminBannerSaveDTO request) {
        return ApiResponse.ok(banners.create(request), RequestIds.current());
    }

    /**
     * 修改 Banner。图片或跳转目标不传则保留原值。
     */
    @Operation(summary = "编辑 Banner")
    @RequirePermission("config:banner:update")
    @AdminOperation(module = "Banner 配置", type = AdminOperationType.UPDATE, description = "编辑 Banner")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminBannerSaveDTO request) {
        banners.update(id, request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
