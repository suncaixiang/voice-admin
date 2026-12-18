package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminRoomSettingService;
import com.voice.admin.module.config.model.request.AdminRoomSettingSaveDTO;
import com.voice.admin.module.config.model.response.AdminRoomSettingVO;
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
 * 房间设置独立于用户设置，查询和编辑分别授权。
 *
 * @author scx
 */
@Tag(name = "房间设置")
@RestController
@RequestMapping("/config/room-settings")
public class AdminRoomSettingController {
    /** 后台房间设置。 */
    @Resource
    private AdminRoomSettingService settings;

    /** 读取全局房间设置，供运营表单回显。 */
    @Operation(summary = "房间设置详情")
    @RequirePermission("config:room-setting:detail")
    @PostMapping("/detail")
    public ApiResponse<AdminRoomSettingVO> get() {
        return ApiResponse.ok(settings.get(), RequestIds.current());
    }

    /** 仅影响后续管理员任命及新建房间的麦位配置，默认封面按展示时的配置读取。 */
    @Operation(summary = "修改房间设置")
    @RequirePermission("config:room-setting:update")
    @AdminOperation(module = "房间设置", type = AdminOperationType.UPDATE, description = "修改房间设置")
    @PostMapping("/update")
    public ApiResponse<Void> update(@Valid @RequestBody AdminRoomSettingSaveDTO request) {
        settings.update(request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
