package com.voice.admin.web.auth;

import com.voice.admin.web.config.AdminWebProperties;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 运营后台来源模式。不启动服务。
 *
 * @author scx
 */
class AdminCorsFilterTest {
    @Test
    void localPortPreflightStopsBeforeLogin() throws ServletException, IOException {
        AdminCorsFilter filter = filter("http://127.0.0.1:*", "http://localhost:*");
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/admin/auth/login");
        request.addHeader("Origin", "http://127.0.0.1:5173");
        request.addHeader("Access-Control-Request-Method", "POST");
        request.addHeader("Access-Control-Request-Headers", "content-type,authorization");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (req, res) -> continued.set(true));

        assertFalse(continued.get());
        assertEquals(204, response.getStatus());
        assertEquals("http://127.0.0.1:5173", response.getHeader("Access-Control-Allow-Origin"));
        assertEquals("GET,POST,OPTIONS", response.getHeader("Access-Control-Allow-Methods"));
        assertTrue(response.getHeader("Access-Control-Allow-Headers").contains("Authorization"));
        assertNull(response.getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    void localhostPostReachesLogin() throws ServletException, IOException {
        AdminCorsFilter filter = filter("http://127.0.0.1:*", "http://localhost:*");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/admin/auth/login");
        request.addHeader("Origin", "http://localhost:3000");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (req, res) -> continued.set(true));

        assertTrue(continued.get());
        assertEquals("http://localhost:3000", response.getHeader("Access-Control-Allow-Origin"));
        assertEquals("X-Request-Id", response.getHeader("Access-Control-Expose-Headers"));
    }

    @Test
    void otherOriginsAndEmptyPatternsStayClosed() throws ServletException, IOException {
        assertPassesWithoutCors(filter("http://127.0.0.1:*", "http://localhost:*"), "https://evil.example");
        assertPassesWithoutCors(filter("http://127.0.0.1:*"), "https://127.0.0.1:5173");
        assertPassesWithoutCors(filter(), "http://127.0.0.1:5173");
        assertPassesWithoutCors(filter("http://127.0.0.1:*"), null);
    }

    private static AdminCorsFilter filter(String... patterns) {
        AdminWebProperties web = new AdminWebProperties();
        web.setCorsOriginPatterns(List.of(patterns));
        return new AdminCorsFilter(web);
    }

    private static void assertPassesWithoutCors(AdminCorsFilter filter, String origin) throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/admin/auth/login");
        if (origin != null) {
            request.addHeader("Origin", origin);
            request.addHeader("Access-Control-Request-Method", "POST");
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (req, res) -> continued.set(true));

        assertTrue(continued.get());
        assertNull(response.getHeader("Access-Control-Allow-Origin"));
    }
}
