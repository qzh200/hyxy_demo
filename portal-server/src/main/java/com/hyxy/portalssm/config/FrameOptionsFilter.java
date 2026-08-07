package com.hyxy.portalssm.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 拦截并丢弃防 iframe 嵌套响应头，保证 Druid 可嵌入前端页面
 */
@Configuration
public class FrameOptionsFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        filterChain.doFilter(request, new HttpServletResponseWrapper(response) {
            @Override
            public void setHeader(String name, String value) {
                if (isFrameHeader(name)) {
                    return;
                }
                super.setHeader(name, value);
            }

            @Override
            public void addHeader(String name, String value) {
                if (isFrameHeader(name)) {
                    return;
                }
                super.addHeader(name, value);
            }

            private boolean isFrameHeader(String name) {
                if (name == null) {
                    return false;
                }
                String lower = name.toLowerCase();
                return "x-frame-options".equals(lower) || "content-security-policy".equals(lower);
            }
        });
    }
}
