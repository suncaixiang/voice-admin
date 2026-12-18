package com.voice.admin.web.room;

import com.voice.admin.module.room.model.request.AdminRoomBackgroundPageQuery;
import com.voice.admin.module.room.model.request.AdminRoomBackgroundSaveDTO;
import com.voice.admin.module.room.model.response.AdminRoomBackgroundVO;
import com.voice.admin.room.service.AdminRoomService;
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
 * 房间背景图库。停用即可，不提供删除。
 *
 * @author scx
 */
@Tag(name = "房间背景")
@RestController
@RequestMapping("/room/backgrounds")
public class AdminRoomBackgroundController {
    /** 后台房间和图库。 */
    @Resource
    private AdminRoomService rooms;

    /**
     * 分页查询背景。含停用。
     */
    @Operation(summary = "房间背景列表")
    @RequirePermission("room:background:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminRoomBackgroundVO>> page(@ParameterObject AdminRoomBackgroundPageQuery query) {
        return ApiResponse.ok(rooms.pageBackgrounds(query), RequestIds.current());
    }

    /**
     * 新增背景。图片先走运营上传。
     */
    @Operation(summary = "新增房间背景")
    @RequirePermission("room:background:create")
    @AdminOperation(module = "房间背景", type = AdminOperationType.CREATE, description = "新增房间背景")
    @PostMapping("/create")
    public ApiResponse<Long> create(@Valid @RequestBody AdminRoomBackgroundSaveDTO request) {
        return ApiResponse.ok(rooms.createBackground(request), RequestIds.current());
    }

    /**
     * 修改背景。对象键不传则保留原图。
     */
    @Operation(summary = "编辑房间背景")
    @RequirePermission("room:background:update")
    @AdminOperation(module = "房间背景", type = AdminOperationType.UPDATE, description = "编辑房间背景")
    @PostMapping("/{id}/update")
    public ApiResponse<Void> update(@PathVariable long id, @Valid @RequestBody AdminRoomBackgroundSaveDTO request) {
        rooms.updateBackground(id, request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
