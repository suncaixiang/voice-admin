package com.voice.admin.web.user;

import com.voice.admin.module.user.model.request.AdminMomentPageQuery;
import com.voice.admin.module.user.model.response.AdminMomentCommentVO;
import com.voice.admin.module.user.model.response.AdminMomentVO;
import com.voice.admin.system.AdminOperation;
import com.voice.admin.system.AdminOperationType;
import com.voice.admin.system.RequirePermission;
import com.voice.admin.user.service.AdminMomentService;
import com.voice.common.api.ApiResponse;
import com.voice.common.api.OffsetPage;
import com.voice.common.api.PageParam;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营后台动态列表、删帖和删评。
 *
 * @author scx
 */
@Tag(name = "动态")
@RestController
@RequestMapping("/user/moments")
public class AdminMomentController {
    /** 后台动态。 */
    @Resource
    private AdminMomentService moments;

    /**
     * 分页查询动态。含已删除。不带关注、点赞数、评论数和作者头像。
     */
    @Operation(summary = "动态列表", description = "含已删除。作者账号已不存在的不返回。只返回动态本身，不带关注、点赞数、评论数和作者头像。")
    @RequirePermission("user:moment:list")
    @GetMapping("/list")
    public ApiResponse<OffsetPage<AdminMomentVO>> page(@ParameterObject AdminMomentPageQuery query) {
        return ApiResponse.ok(moments.page(query), RequestIds.current());
    }

    /**
     * 运营直接软删动态。
     */
    @Operation(summary = "删除动态")
    @RequirePermission("user:moment:delete")
    @AdminOperation(module = "动态", type = AdminOperationType.DELETE, description = "删除动态")
    @PostMapping("/{id}/delete")
    public ApiResponse<Void> delete(@PathVariable long id) {
        moments.delete(id);
        return ApiResponse.ok(null, RequestIds.current());
    }

    /**
     * 该动态评论列表，可含已删除。
     */
    @Operation(summary = "动态评论")
    @RequirePermission("user:moment:list")
    @GetMapping("/{id}/comments")
    public ApiResponse<OffsetPage<AdminMomentCommentVO>> comments(@PathVariable long id, @ParameterObject PageParam query) {
        return ApiResponse.ok(moments.comments(id, query), RequestIds.current());
    }

    /**
     * 运营软删评论。删一级评论时一并软删其下回复。
     */
    @Operation(summary = "删除评论")
    @RequirePermission("user:moment:comment-delete")
    @AdminOperation(module = "动态", type = AdminOperationType.DELETE, description = "删除评论")
    @PostMapping("/comments/{commentId}/delete")
    public ApiResponse<Void> deleteComment(@PathVariable long commentId) {
        moments.deleteComment(commentId);
        return ApiResponse.ok(null, RequestIds.current());
    }
}
