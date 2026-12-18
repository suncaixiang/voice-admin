package com.voice.admin.web.auth;

import com.voice.admin.module.auth.model.request.AdminLoginDTO;
import com.voice.admin.module.auth.model.request.AdminPasswordDTO;
import com.voice.admin.module.auth.model.response.AdminLoginVO;
import com.voice.admin.module.auth.model.response.AdminProfileVO;
import com.voice.admin.module.system.model.response.AdminMenuVO;
import com.voice.admin.support.AdminContext;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.model.AdminLoginCommand;
import com.voice.admin.system.service.AdminAuthService;
import com.voice.admin.system.service.AdminMenuService;
import com.voice.admin.system.service.AdminUserService;
import com.voice.common.api.ApiResponse;
import com.voice.infrastructure.config.VoiceProperties;
import com.voice.infrastructure.web.ClientAddresses;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台登录和当前账号。
 *
 * @author scx
 */
@Tag(name = "后台登录")
@RestController
@RequestMapping("/auth")
public class AdminAuthController {
    /** 登录和当前账号。 */
    @Resource
    private AdminAuthService auth;
    /** 修改当前账号密码。 */
    @Resource
    private AdminUserService users;
    /** 当前账号可见菜单。 */
    @Resource
    private AdminMenuService menus;
    /** 是否信任转发头里的客户端 IP。 */
    @Resource
    private VoiceProperties properties;

    /**
     * 账号密码登录，返回一张 2 小时 Token。
     */
    @Operation(summary = "登录", description = "账号或密码不正确都返回 40101。连续失败过多返回 42900。")
    @PostMapping("/login")
    public ApiResponse<AdminLoginVO> login(@Valid @RequestBody AdminLoginDTO request, HttpServletRequest http, HttpServletResponse response) {
        noStore(response);
        AdminLoginCommand command = request.clone(AdminLoginCommand.class);
        // 请求来源只采信服务端解析结果，防止未来 DTO 同名字段覆盖审计信息。
        command.setIp(ClientAddresses.clientIp(http, properties.getSecurity().isTrustForwarded()));
        command.setUserAgent(http.getHeader("User-Agent"));
        return ApiResponse.ok(auth.login(command), RequestIds.current());
    }

    /**
     * 作废当前 Token。
     */
    @Operation(summary = "退出")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        AdminContext.Session session = AdminContext.require();
        auth.logout(session.userId(), session.tokenHash());
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 当前账号和角色。
     */
    @Operation(summary = "当前账号")
    @GetMapping("/profile")
    public ApiResponse<AdminProfileVO> profile() {
        AdminContext.Session session = AdminContext.require();
        return ApiResponse.ok(auth.load(session.userId(), session.protectedAdmin()), RequestIds.current());
    }

    /**
     * 当前账号可见的菜单树。
     */
    @Operation(summary = "当前菜单")
    @GetMapping("/menus")
    public ApiResponse<List<AdminMenuVO>> menus() {
        return ApiResponse.ok(menus.visibleOf(AdminContext.require().userId()), RequestIds.current());
    }

    /**
     * 当前账号的权限标识。
     */
    @Operation(summary = "当前权限")
    @GetMapping("/permissions")
    public ApiResponse<List<String>> permissions() {
        return ApiResponse.ok(List.copyOf(AdminContext.require().permissions()), RequestIds.current());
    }

    /**
     * 修改自己的密码。成功后全部 Token 失效。
     */
    @Operation(summary = "修改密码")
    @AdminOperation(module = "认证", type = AdminOperationType.UPDATE, description = "修改密码")
    @PostMapping("/password")
    public ApiResponse<Void> password(@Valid @RequestBody AdminPasswordDTO request) {
        users.changePassword(AdminContext.require().userId(), request.getOldPassword(), request.getNewPassword());
        return ApiResponse.ok(null, RequestIds.current());
    }

    private static void noStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }
}
