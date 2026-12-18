package com.voice.admin.web.auth;

import com.voice.admin.web.config.AdminWebProperties;
import com.voice.infrastructure.web.RequestIds;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 按来源模式放行浏览器。预检在登录校验之前结束。不匹配的来源继续进入接口，但不写跨域头。
 *
 * @author scx
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AdminCorsFilter extends OncePerRequestFilter {
    static final String ALLOW_HEADERS = "Content-Type,Authorization";
    static final String ALLOW_METHODS = "GET,POST,OPTIONS";

    private final CorsConfiguration cors = new CorsConfiguration();

    public AdminCorsFilter(AdminWebProperties web) {
        List<String> patterns = web.getCorsOriginPatterns();
        // 没配来源时不写入允许列表，浏览器跨域不会被放开成任意域。
        if (patterns != null && !patterns.isEmpty()) {
            cors.setAllowedOriginPatterns(patterns);
        }
        cors.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        cors.setExposedHeaders(List.of(RequestIds.HEADER));
        cors.setMaxAge(3600L);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        String allowed = origin == null ? null : cors.checkOrigin(origin);
        // 没有 Origin 或不在名单里：请求照常进入接口，只是不写跨域头。
        if (allowed == null) {
            filterChain.doFilter(request, response);
            return;
        }
        response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, allowed);
        // 按来源变化的响应不能被缓存成另一来源的结果。
        response.setHeader(HttpHeaders.VARY, HttpHeaders.ORIGIN);
        response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, RequestIds.HEADER);
        if (!CorsUtils.isPreFlightRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        // 预检没有业务 Token。在登录校验前结束，避免 OPTIONS 被当成未登录。
        response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, ALLOW_METHODS);
        response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, ALLOW_HEADERS);
        response.setHeader(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600");
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
