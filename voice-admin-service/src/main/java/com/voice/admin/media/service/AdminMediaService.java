package com.voice.admin.media.service;

import com.voice.admin.module.media.model.response.AdminMediaObjectVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 运营后台图片上传。存储规则在 Core。
 *
 * @author scx
 */
public interface AdminMediaService {
    /**
     * 按场景上传图片。
     *
     * @param scene 场景名
     * @param file  图片
     * @return 对象键和地址
     */
    AdminMediaObjectVO uploadImage(String scene, MultipartFile file);
}
