package com.voice.admin.web.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voice.admin.VoiceAdminApplication;
import com.voice.config.service.CountryService;
import com.voice.infrastructure.agora.AgoraChatClient;
import com.voice.infrastructure.agora.AgoraChatProperties;
import com.voice.infrastructure.config.VoiceProperties;
import com.voice.infrastructure.contentsecurity.ContentSecurityService;
import com.voice.infrastructure.media.MediaStorageService;
import com.voice.infrastructure.redis.RedisObjectCache;
import com.voice.room.service.RoomService;
import com.voice.user.im.ImRegisterScheduler;
import com.voice.user.manager.UserRelationRecalcScheduler;
import com.voice.user.service.MomentService;
import com.voice.user.service.UserFeedbackService;
import com.voice.user.service.UserPresenceService;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.mapper.MapperFactoryBean;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * 验证后台双数据源下公共业务的装配范围和 Mapper 归属。
 *
 * @author scx
 */
class UserLibraryConfigTest {
    /** 使用真实的业务配置和 Mapper 工厂，外部存储及审核客户端不连接远端。 */
    @Test
    void scansBusinessComponentsWithoutEnablingScheduling() {
        // 组件可以正常注册，后台入口不能开启定时调度。
        assertThat(AnnotatedElementUtils.hasAnnotation(VoiceAdminApplication.class, EnableScheduling.class)).isFalse();
        new ApplicationContextRunner()
                .withUserConfiguration(AdminDataSourceConfig.class, UserLibraryConfig.class)
                .withPropertyValues("voice.user-datasource.url=jdbc:mysql://localhost/voice",
                        "spring.datasource.hikari.maximum-pool-size=6", "voice.user-datasource.hikari.maximum-pool-size=9")
                .withBean(DataSourceProperties.class, UserLibraryConfigTest::adminDatabase)
                .withBean(AgoraChatProperties.class, AgoraChatProperties::new)
                .withBean(AgoraChatClient.class, () -> mock(AgoraChatClient.class))
                .withBean(VoiceProperties.class, VoiceProperties::new)
                .withBean(ObjectMapper.class, ObjectMapper::new)
                .withBean(RedissonClient.class, () -> mock(RedissonClient.class))
                .withBean(RedisObjectCache.class, () -> mock(RedisObjectCache.class))
                .withBean(MediaStorageService.class, () -> mock(MediaStorageService.class))
                .withBean(ContentSecurityService.class, () -> mock(ContentSecurityService.class))
                .withBean("applicationTaskExecutor", SyncTaskExecutor.class, SyncTaskExecutor::new)
                .withBean(TransactionTemplate.class, () -> mock(TransactionTemplate.class))
                .run(context -> {
                    assertThat(context).hasNotFailed().hasSingleBean(UserFeedbackService.class)
                            .hasSingleBean(UserPresenceService.class).hasSingleBean(MomentService.class)
                            .hasSingleBean(RoomService.class).hasSingleBean(CountryService.class)
                            .doesNotHaveBean(ImRegisterScheduler.class).doesNotHaveBean(UserRelationRecalcScheduler.class)
                            .doesNotHaveBean(com.voice.user.manager.CountryDatabaseUpdater.class)
                            .doesNotHaveBean(ScheduledAnnotationBeanPostProcessor.class);
                    assertThat(context.getBean("dataSource", com.zaxxer.hikari.HikariDataSource.class)
                            .getMaximumPoolSize()).isEqualTo(6);
                    assertThat(context.getBean("userDataSource", com.zaxxer.hikari.HikariDataSource.class)
                            .getMaximumPoolSize()).isEqualTo(9);
                    // 分别检查三个业务包，避免 Mapper 回退到后台主库。
                    var factory = context.getBean("userSqlSessionFactory", SqlSessionFactory.class);
                    assertThat(factory).isNotSameAs(context.getBean("sqlSessionFactory"));
                    for (String name : new String[]{"countryMapper", "userFeedbackMapper", "userImAccountMapper", "roomInfoMapper"}) {
                        var mapper = (MapperFactoryBean<?>) context.getBean("&" + name);
                        assertThat(mapper.getSqlSessionFactory()).isSameAs(factory);
                    }
                });
    }

    /** 后台库只初始化连接池配置，不执行 SQL。 */
    private static DataSourceProperties adminDatabase() {
        var properties = new DataSourceProperties();
        properties.setUrl("jdbc:mysql://localhost/voice_admin");
        return properties;
    }
}
