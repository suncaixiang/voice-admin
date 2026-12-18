package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminCountryService;
import com.voice.admin.module.config.model.request.AdminCountryPageQuery;
import com.voice.admin.module.config.model.request.AdminCountrySaveDTO;
import com.voice.admin.module.config.model.response.AdminCountryVO;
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
 * 国家配置。数据在 voice 库，规则在 voice-core-config。不提供删除，停用即可。
 * 旗帜只保存公开地址，文件不落本地。
 *
 * @author scx
 */
@Tag(name = "国家配置")
@RestController
@RequestMapping("/config/countries")
public class AdminCountryController {
    /** 后台国家配置。 */
    @Resource
    private AdminCountryService countries;

    /**
     * 分页查询国家。包含停用的记录，不走客户端缓存。
     */
    @Operation(summary = "国家列表")
    @RequirePermission("config:country:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminCountryVO>> page(@ParameterObject AdminCountryPageQuery query) {
        return ApiResponse.ok(countries.page(query), RequestIds.current());
    }

    /**
     * 国家详情。
     */
    @Operation(summary = "国家详情")
    @RequirePermission("config:country:list")
    @GetMapping("/{id}/detail")
    public ApiResponse<AdminCountryVO> get(@PathVariable long id) {
        return ApiResponse.ok(countries.get(id), RequestIds.current());
    }

    /**
     * 新增国家。
     */
    @Operation(summary = "新增国家")
    @RequirePermission("config:country:create")
    @AdminOperation(module = "国家配置", type = AdminOperationType.CREATE, description = "新增国家")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminCountrySaveDTO request) {
        return ApiResponse.ok(countries.create(request), RequestIds.current());
    }

    /**
     * 修改国家。
     */
    @Operation(summary = "编辑国家")
    @RequirePermission("config:country:update")
    @AdminOperation(module = "国家配置", type = AdminOperationType.UPDATE, description = "编辑国家")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminCountrySaveDTO request) {
        countries.update(id, request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
