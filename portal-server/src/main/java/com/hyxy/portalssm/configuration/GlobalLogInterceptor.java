package com.hyxy.portalssm.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyxy.portalssm.entity.Log;
import com.hyxy.portalssm.entity.LogMap;
import com.hyxy.portalssm.mapper.LogMapMapper;
import com.hyxy.portalssm.security.LoginUser;
import com.hyxy.portalssm.service.LogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.InetAddress;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 全局操作日志拦截器（对齐原 GlobalLogInceptor）
 */
@Component
@RequiredArgsConstructor
public class GlobalLogInterceptor implements HandlerInterceptor {

    private static final long CACHE_TTL_MS = 60_000L;
    private final LogMapMapper logMapMapper;
    private final LogService logService;
    private final ObjectMapper objectMapper;
    private final Map<String, String> actionCache = new ConcurrentHashMap<>();
    private volatile long cacheLoadedAt = 0L;

    public static String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            if ("127.0.0.1".equals(ip) || "https://example.net/id/garnet".equals(ip)) {
                try {
                    ip = InetAddress.getLocalHost().getHostAddress();
                } catch (Exception ignored) {
                    // keep loopback
                }
            }
        }
        if (ip != null && ip.length() > 15 && ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(','));
        }
        return ip;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        try {
            String url = request.getServletPath();
            if (shouldSkip(url)) {
                return;
            }
            Log log = new Log();
            log.setUrl(url);
            log.setMethod(request.getMethod());
            log.setIp(getIpAddress(request));
            log.setTime(new Date());
            log.setAction(resolveAction(url));
            log.setRequest(objectMapper.writeValueAsString(maskParams(request.getParameterMap())));

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
                log.setUserId(loginUser.getUser().getId());
                log.setUsername(loginUser.getUser().getUsername());
                log.setNickname(loginUser.getUser().getNickname());
            }
            logService.insertLog(log);
        } catch (Exception ignored) {
            // 日志写入失败不影响主业务
        }
    }

    private boolean shouldSkip(String url) {
        if (url == null) {
            return true;
        }
        return url.startsWith("/druid")
                || url.startsWith("/doc.html")
                || url.startsWith("/webjars")
                || url.startsWith("/v3/api-docs")
                || url.startsWith("/swagger")
                || url.startsWith("/favicon");
    }

    private String resolveAction(String url) {
        refreshCacheIfNeeded();
        return actionCache.get(url);
    }

    private void refreshCacheIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - cacheLoadedAt < CACHE_TTL_MS && !actionCache.isEmpty()) {
            return;
        }
        synchronized (this) {
            if (now - cacheLoadedAt < CACHE_TTL_MS && !actionCache.isEmpty()) {
                return;
            }
            List<LogMap> list = logMapMapper.selectList(null);
            Map<String, String> map = new HashMap<>();
            for (LogMap item : list) {
                if (item.getUrl() != null) {
                    map.put(item.getUrl(), item.getAction());
                }
            }
            actionCache.clear();
            actionCache.putAll(map);
            cacheLoadedAt = System.currentTimeMillis();
        }
    }

    private Map<String, String[]> maskParams(Map<String, String[]> params) {
        Map<String, String[]> copy = new HashMap<>();
        if (params == null) {
            return copy;
        }
        params.forEach((key, value) -> {
            if (key != null && key.toLowerCase().contains("password")) {
                copy.put(key, new String[]{"******"});
            } else {
                copy.put(key, value);
            }
        });
        return copy;
    }
}
