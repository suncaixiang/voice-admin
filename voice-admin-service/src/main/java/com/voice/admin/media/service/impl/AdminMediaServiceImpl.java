package com.voice.admin.media.service.impl;

import com.voice.admin.media.service.AdminMediaService;
import com.voice.admin.module.media.model.response.AdminMediaObjectVO;
import com.voice.user.service.MediaResourceService;
import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.infrastructure.media.ImageScene;
import com.voice.infrastructure.media.model.MediaUpload;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 运营后台图片上传。
 *
 * @author scx
 */
@Service
public class AdminMediaServiceImpl implements AdminMediaService {
    /** 与 App 共用媒体上传和登记服务。 */
    @Resource
    private MediaResourceService resources;

    @Override
    public AdminMediaObjectVO uploadImage(String scene, MultipartFile file) {
        ImageScene parsed = ImageScene.parse(scene);
        // 用户头像和动态图走客户端上传和审核。后台只能传运营图。
        if (parsed != ImageScene.ADMIN) {
            throw new BizException(ErrorCode.BAD_REQUEST, "图片场景不正确");
        }
        // 运营图不关联 App 用户，响应只暴露对象键和展示地址。
        var upload = new MediaUpload(parsed, file, file == null ? 0L : file.getSize());
        return resources.upload(upload).clone(AdminMediaObjectVO.class);
    }
}
