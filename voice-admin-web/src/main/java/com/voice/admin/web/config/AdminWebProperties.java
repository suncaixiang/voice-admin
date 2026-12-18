package com.voice.admin.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 运营后台浏览器来源。默认空，测试环境按模式放行本机页面。
 *
 * @author scx
 */
@Data
@Component
@ConfigurationProperties(prefix = "voice.web")
public class AdminWebProperties {
    /** 允许的来源模式，例如 http://127.0.0.1:*。 */
    private List<String> corsOriginPatterns = new ArrayList<>();
}
