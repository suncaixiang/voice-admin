package com.voice.admin;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 运营后台服务入口。
 *
 * @author scx
 */
@MapperScan(basePackages = "com.voice.admin", annotationClass = Mapper.class, sqlSessionFactoryRef = "sqlSessionFactory")
@SpringBootApplication(scanBasePackages = {"com.voice.admin", "com.voice.infrastructure"})
public class VoiceAdminApplication {
    private static final Logger log = LoggerFactory.getLogger(VoiceAdminApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(VoiceAdminApplication.class, args);
        log.info("Server start success");
    }
}
