package com.voice.admin.web.config;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.voice.config.cache.BannerCache;
import com.voice.config.cache.CountryCache;
import com.voice.config.cache.SensitiveWordCache;
import com.voice.config.cache.UserSettingCache;
import com.voice.config.service.impl.BannerServiceImpl;
import com.voice.config.service.impl.CountryServiceImpl;
import com.voice.config.service.impl.SensitiveWordServiceImpl;
import com.voice.config.service.impl.UserSettingServiceImpl;
import com.voice.room.service.impl.RoomServiceImpl;
import com.voice.user.service.impl.AdminMomentSupport;
import com.voice.user.service.impl.MediaChangeServiceImpl;
import com.voice.user.service.impl.MediaResourceServiceImpl;
import com.voice.user.service.impl.MediaReviewCoordinator;
import com.voice.user.service.impl.MediaReviewHandlers;
import com.voice.user.service.impl.MediaReviewServiceImpl;
import com.voice.user.service.impl.MomentCommentSupport;
import com.voice.user.service.impl.MomentImageReviewServiceImpl;
import com.voice.user.service.impl.MomentRowSupport;
import com.voice.user.service.impl.MomentServiceImpl;
import com.voice.user.service.impl.MomentViewSupport;
import com.voice.user.service.impl.OnlineUserListSupport;
import com.voice.user.service.impl.RelationListSupport;
import com.voice.user.service.impl.UsableUserIdsImpl;
import com.voice.user.service.impl.UserFeedbackServiceImpl;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.StringUtils;

/**
 * 把 voice 库交给基础配置。后台库仍然只放系统设置。
 *
 * @author scx
 */
@Configuration
@EnableConfigurationProperties(UserDataSourceProperties.class)
@Import({SensitiveWordServiceImpl.class, SensitiveWordCache.class, UserSettingServiceImpl.class, UserSettingCache.class,
        CountryServiceImpl.class, CountryCache.class, BannerServiceImpl.class, BannerCache.class,
        UsableUserIdsImpl.class, MediaResourceServiceImpl.class,
        MediaChangeServiceImpl.class, MediaReviewServiceImpl.class, MediaReviewCoordinator.class, MediaReviewHandlers.class,
        MomentServiceImpl.class, MomentImageReviewServiceImpl.class, MomentViewSupport.class,
        MomentRowSupport.class, AdminMomentSupport.class, MomentCommentSupport.class, RelationListSupport.class,
        OnlineUserListSupport.class, UserFeedbackServiceImpl.class,
        com.voice.user.manager.LoginSessions.class, com.voice.user.service.impl.UserPresenceServiceImpl.class})
@org.springframework.context.annotation.ComponentScan(basePackageClasses = RoomServiceImpl.class)
@MapperScan(basePackages = {"com.voice.config.dao", "com.voice.user.dao", "com.voice.room.dao"},
        annotationClass = Mapper.class, sqlSessionFactoryRef = "userSqlSessionFactory")
public class UserLibraryConfig {
    /**
     * 用户库连接池。时区和后台库一致。
     */
    @Bean
    public DataSource userDataSource(UserDataSourceProperties properties) {
        if (!StringUtils.hasText(properties.getUrl())) {
            // 启动时就失败。拖到第一次查用户库时，后台接口会以连接错误而不是配置错误暴露。
            throw new IllegalStateException("voice.user-datasource.url 未配置");
        }
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(properties.getUrl());
        dataSource.setUsername(properties.getUsername());
        dataSource.setPassword(properties.getPassword());
        // 业务时间是 GMT+3。这个池不设置的话，和后台库读到的时间会对不上。
        dataSource.setConnectionInitSql("SET time_zone = '+03:00'");
        dataSource.setPoolName("voice-user");
        return dataSource;
    }

    /**
     * 给 voice 库的配置和图片记录使用，不替换后台库的会话工厂。
     */
    @Bean
    public SqlSessionFactory userSqlSessionFactory(@Qualifier("userDataSource") DataSource userDataSource,
                                                   MybatisPlusInterceptor pagination) throws Exception {
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(userDataSource);
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        factory.setConfiguration(configuration);
        factory.setPlugins(pagination);
        return factory.getObject();
    }

    /**
     * voice 库的事务。图片审核要同时改审核记录、资源和用户已公开的图。
     */
    @Bean(name = "userTransactionManager")
    public PlatformTransactionManager userTransactionManager(@Qualifier("userDataSource") DataSource userDataSource) {
        return new DataSourceTransactionManager(userDataSource);
    }
}
