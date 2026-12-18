package com.voice.admin.media.service.impl;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import com.voice.infrastructure.media.ImageScene;
import com.voice.infrastructure.media.model.MediaUpload;
import com.voice.infrastructure.media.model.StoredObject;
import com.voice.user.service.MediaResourceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 验证运营上传只允许后台场景，复用统一上传后保留原有响应字段。
 *
 * @author scx
 */
class AdminMediaServiceImplTest {
    /** 模拟共用的媒体上传服务。 */
    private final MediaResourceService resources = mock(MediaResourceService.class);
    /** 后台上传入口。 */
    private final AdminMediaServiceImpl service = new AdminMediaServiceImpl();
    /** 场景校验通过后交给 Core 读取的文件。 */
    private final MockMultipartFile file = new MockMultipartFile("file", new byte[16]);

    /** 隔离外部存储和资源表。 */
    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "resources", resources);
    }

    /** 运营图片不关联 App 账号，只返回对象键和公开地址。 */
    @Test
    void uploadsAdminImage() {
        var upload = new MediaUpload(ImageScene.ADMIN, file, file.getSize());
        var stored = new StoredObject();
        stored.setObjectKey("admin/example.png");
        stored.setUrl("https://example.invalid/admin/example.png");
        when(resources.upload(upload)).thenReturn(stored);
        var result = service.uploadImage(" admin ", file);
        verify(resources).upload(upload);
        assertEquals(stored.getObjectKey(), result.getObjectKey());
        assertEquals(stored.getUrl(), result.getUrl());
    }

    /** 后台不能上传反馈或其他用户资源。 */
    @ParameterizedTest
    @EnumSource(value = ImageScene.class, mode = EnumSource.Mode.EXCLUDE, names = "ADMIN")
    void rejectsAppScenes(ImageScene scene) {
        var error = assertThrows(BizException.class, () -> service.uploadImage(scene.name(), file));
        assertEquals(ErrorCode.BAD_REQUEST, error.errorCode());
        verifyNoInteractions(resources);
    }
}
