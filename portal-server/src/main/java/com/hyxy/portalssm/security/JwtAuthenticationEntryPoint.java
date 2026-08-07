package com.hyxy.portalssm.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyxy.portalssm.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 未登录 / Token 过期处理：
 * - 浏览器页面访问：重定向到前端登录页
 * - Ajax / API 请求：返回 JSON 401，由前端跳转登录页
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.frontend-login-url:http://localhost:5173/login}")
    private String frontendLoginUrl;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        if (isBrowserPageRequest(request)) {
            response.sendRedirect(frontendLoginUrl);
            return;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.fail(401, "未登录或登录已过期"));
    }

    private boolean isBrowserPageRequest(HttpServletRequest request) {
        // iframe 内请求不要做页面重定向，避免嵌套异常
        String dest = request.getHeader("Sec-Fetch-Dest");
        if ("iframe".equalsIgnoreCase(dest)) {
            return false;
        }
        String ajax = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(ajax)) {
            return false;
        }
        String accept = request.getHeader("Accept");
        if (!StringUtils.hasText(accept)) {
            return false;
        }
        return accept.contains("text/html") && !accept.contains("application/json");
    }
}
