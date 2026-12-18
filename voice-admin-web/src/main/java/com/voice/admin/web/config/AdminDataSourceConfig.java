package com.voice.admin.web.config;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.voice.config.mybatis.MysqlPaginationConfiguration;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * 后台库。voice 库的数据源存在时，Spring 不再自动创建这一套，所以在这里显式声明。
 *
 * @author scx
 */
@Configuration
@Import(MysqlPaginationConfiguration.class)
public class AdminDataSourceConfig {
    /** 未指定事务管理器的后台写入必须提交到后台库。 */
    @Bean
    @Primary
    public org.springframework.jdbc.support.JdbcTransactionManager transactionManager(
            @Qualifier("dataSource") DataSource dataSource) {
        return new org.springframework.jdbc.support.JdbcTransactionManager(dataSource);
    }

    /**
     * 后台库连接池。系统设置表在这里。
     */
    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties properties) {
        HikariDataSource dataSource = properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
        dataSource.setConnectionInitSql("SET time_zone = '+03:00'");
        dataSource.setPoolName("voice-admin");
        return dataSource;
    }

    /**
     * 后台库会话工厂。com.voice.admin 的 Mapper 使用这一份。
     */
    @Bean(name = "sqlSessionFactory")
    @Primary
    public SqlSessionFactory sqlSessionFactory(@Qualifier("dataSource") DataSource dataSource,
                                               MybatisPlusInterceptor pagination) throws Exception {
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        factory.setConfiguration(configuration);
        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        dbConfig.setIdType(IdType.AUTO);
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setDbConfig(dbConfig);
        factory.setGlobalConfig(globalConfig);
        factory.setPlugins(pagination);
        return factory.getObject();
    }
}
