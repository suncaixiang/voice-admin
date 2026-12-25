package com.voice.admin.web.room;

import com.voice.admin.module.room.model.request.AdminRoomDissolvePageQuery;
import com.voice.admin.module.room.model.request.AdminRoomDissolveReviewDTO;
import com.voice.admin.module.room.model.response.AdminRoomDissolveVO;
import com.voice.admin.module.room.model.request.AdminRoomCreateDTO;
import com.voice.admin.module.room.model.request.AdminRoomPageQuery;
import com.voice.admin.module.room.model.response.AdminRoomVO;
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
import jakarta.validation.constraints.Pattern;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台房间。代建和解散走 Core，本仓库只做权限和操作日志。
 *
 * @author scx
 */
@Tag(name = "房间")
@RestController
@RequestMapping("/room")
public class AdminRoomController {
    /** 后台房间。 */
    @Resource
    private AdminRoomService rooms;

    /**
     * 分页查询房间。含已解散。
     */
    @Operation(summary = "房间列表")
    @RequirePermission("room:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminRoomVO>> page(@ParameterObject AdminRoomPageQuery query) {
        return ApiResponse.ok(rooms.page(query), RequestIds.current());
    }

    /**
     * 代建房间。该用户已有未解散的房间时返回 40903。
     */
    @Operation(summary = "代建房间")
    @RequirePermission("room:create")
    @AdminOperation(module = "房间", type = AdminOperationType.CREATE, description = "代建房间")
    @PostMapping("/create")
    public ApiResponse<AdminRoomVO> create(@Valid @RequestBody AdminRoomCreateDTO request) {
        return ApiResponse.ok(rooms.create(request), RequestIds.current());
    }

    /** 按申请到期时间展示记录。 */
    @Operation(summary = "房间解散申请列表")
    @RequirePermission("room:dissolve:list")
    @PostMapping("/dissolve/list")
    public ApiResponse<OffsetPage<AdminRoomDissolveVO>> dissolveRequests(
            @Valid @RequestBody AdminRoomDissolvePageQuery query) {
        return ApiResponse.ok(rooms.dissolveRequests(query), RequestIds.current());
    }

    /** 按申请编号审核，防止误处理同一房间后续的新申请。 */
    @Operation(summary = "审核房间解散申请")
    @RequirePermission("room:dissolve:review")
    @AdminOperation(module = "房间", type = AdminOperationType.UPDATE, description = "审核解散申请")
    @PostMapping("/dissolve/review")
    public ApiResponse<Void> reviewDissolve(@Valid @RequestBody AdminRoomDissolveReviewDTO request) {
        rooms.reviewDissolve(request);
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 解散一间仍有效的房间。
     */
    @Operation(summary = "解散房间")
    @RequirePermission("room:dissolve")
    @AdminOperation(module = "房间", type = AdminOperationType.DELETE, description = "解散房间")
    @PostMapping("/{roomNo}/dissolve")
    public ApiResponse<Void> dissolve(@PathVariable("roomNo") @Pattern(regexp = "[0-9]{7}") String roomNo) {
        rooms.dissolve(roomNo);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
