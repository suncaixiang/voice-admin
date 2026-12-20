package com.voice.admin.web.media;

import com.voice.admin.media.service.AdminMediaService;
import com.voice.admin.module.media.model.response.AdminMediaObjectVO;
import com.voice.common.api.ApiResponse;
import com.voice.infrastructure.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 运营后台图片上传。只要求登录，不单独配置权限。
 *
 * @author scx
 */
@Tag(name = "媒体")
@RestController
@RequestMapping("/media")
public class AdminMediaController {
    @Resource
    private AdminMediaService media;

    /**
     * 按场景上传图片。
     */
    @Operation(summary = "上传图片", description = "需要登录。scene 只取 ADMIN。旗帜、Banner、用户默认图都用这个场景，不区分用途，不审核。单文件最多 50 MiB，整请求最多 52 MiB。按文件头识别图片，保存时提交 objectKey。")
    @PostMapping("/images/upload")
    public ApiResponse<AdminMediaObjectVO> uploadImage(@RequestParam("scene") String scene, @RequestPart("file") MultipartFile file) {
        return ApiResponse.ok(media.uploadImage(scene, file), RequestIds.current());
    }
}
