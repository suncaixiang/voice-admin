package com.voice.admin.web.config;

import com.voice.user.service.impl.OnlineUserListSupport;
import com.voice.user.service.impl.RelationListSupport;
import com.voice.user.service.impl.UserFeedbackServiceImpl;
import com.voice.user.service.impl.UserPresenceServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 后台按需引入用户服务，房间成员依赖的在线状态服务必须能一同加载。
 *
 * @author scx
 */
class UserLibraryConfigTest {
    /** 反馈查询在用户库执行，后台需要显式引入用户反馈服务。 */
    @Test
    void includesUserFeedbackService() {
        var imports = List.of(UserLibraryConfig.class.getAnnotation(Import.class).value());
        assertTrue(imports.contains(UserFeedbackServiceImpl.class));
    }

    /** 后台不扫描整个用户模块，需要显式注册在线状态服务及其名单依赖。 */
    @Test
    void includesPresenceAndItsListDependencies() {
        var imports = List.of(UserLibraryConfig.class.getAnnotation(Import.class).value());
        assertTrue(imports.containsAll(List.of(UserPresenceServiceImpl.class,
                OnlineUserListSupport.class, RelationListSupport.class)));
    }
}
