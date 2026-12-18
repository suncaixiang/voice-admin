package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminSensitiveWordService;
import com.voice.admin.module.config.model.request.AdminSensitiveWordPageQuery;
import com.voice.admin.module.config.model.request.AdminSensitiveWordSaveDTO;
import com.voice.admin.module.config.model.response.AdminSensitiveWordVO;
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
 * 屏蔽词。数据在 voice 库，规则在 voice-core-config。
 *
 * @author scx
 */
@Tag(name = "屏蔽词")
@RestController
@RequestMapping("/config/sensitive-words")
public class AdminSensitiveWordController {
    /** 后台屏蔽词。 */
    @Resource
    private AdminSensitiveWordService words;

    /**
     * 分页查询屏蔽词。
     */
    @Operation(summary = "屏蔽词列表")
    @RequirePermission("config:sensitive-word:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminSensitiveWordVO>> page(@ParameterObject AdminSensitiveWordPageQuery query) {
        return ApiResponse.ok(words.page(query), RequestIds.current());
    }

    /**
     * 屏蔽词详情。
     */
    @Operation(summary = "屏蔽词详情")
    @RequirePermission("config:sensitive-word:list")
    @GetMapping("/{id}/detail")
    public ApiResponse<AdminSensitiveWordVO> get(@PathVariable long id) {
        return ApiResponse.ok(words.get(id), RequestIds.current());
    }

    /**
     * 新增屏蔽词。匹配缓存会清掉，下一次昵称过滤重新读库。
     */
    @Operation(summary = "新增屏蔽词")
    @RequirePermission("config:sensitive-word:create")
    @AdminOperation(module = "屏蔽词", type = AdminOperationType.CREATE, description = "新增屏蔽词")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminSensitiveWordSaveDTO request) {
        return ApiResponse.ok(words.create(request), RequestIds.current());
    }

    /**
     * 修改屏蔽词。
     */
    @Operation(summary = "编辑屏蔽词")
    @RequirePermission("config:sensitive-word:update")
    @AdminOperation(module = "屏蔽词", type = AdminOperationType.UPDATE, description = "编辑屏蔽词")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminSensitiveWordSaveDTO request) {
        words.update(id, request);
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 删除屏蔽词。
     */
    @Operation(summary = "删除屏蔽词")
    @RequirePermission("config:sensitive-word:delete")
    @AdminOperation(module = "屏蔽词", type = AdminOperationType.DELETE, description = "删除屏蔽词")
    @PostMapping("/{id}/delete")
    public ApiResponse<Void> delete(@PathVariable long id) {
        words.delete(id);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
