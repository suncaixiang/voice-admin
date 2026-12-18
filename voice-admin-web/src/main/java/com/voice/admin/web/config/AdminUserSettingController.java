package com.voice.admin.web.config;

import com.voice.admin.config.service.AdminUserSettingService;
import com.voice.admin.module.config.model.request.AdminUserSettingSaveDTO;
import com.voice.admin.module.config.model.response.AdminUserSettingVO;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.RequirePermission;
import com.voice.common.api.ApiResponse;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户设置。只有一行，可以查看和修改。
 *
 * @author scx
 */
@Tag(name = "用户设置")
@RestController
@RequestMapping("/config/user-settings")
public class AdminUserSettingController {
    /** 后台用户设置。 */
    @Resource
    private AdminUserSettingService settings;

    /**
     * 读取用户设置。
     */
    @Operation(summary = "用户设置")
    @RequirePermission("config:user-setting:detail")
    @GetMapping("/detail")
    public ApiResponse<AdminUserSettingVO> get() {
        return ApiResponse.ok(settings.get(), RequestIds.current());
    }

    /**
     * 全量修改用户设置。四项上限和五个运营图片对象键校验通过后才能保存。
     */
    @Operation(summary = "修改用户设置", description = "九个字段均必填。四项上限必须为正整数，五张默认图传 ADMIN 场景已上传的对象键。"
            + "未更换的图片也要回传详情中的原对象键，不能用地址代替。")
    @RequirePermission("config:user-setting:update")
    @AdminOperation(module = "用户设置", type = AdminOperationType.UPDATE, description = "修改用户设置")
    @PostMapping("/update")
    public ApiResponse<Void> update(@Valid @RequestBody AdminUserSettingSaveDTO request) {
        settings.update(request);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
