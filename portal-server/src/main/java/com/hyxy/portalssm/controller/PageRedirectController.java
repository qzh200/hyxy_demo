package com.hyxy.portalssm.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 兼容原系统页面路径，未登录或过期时由 Security 拦截；
 * 已放行场景下也统一导向前端登录/首页入口。
 */
@Controller
public class PageRedirectController {

    @Value("${app.frontend-login-url:http://localhost:5173/login}")
    private String frontendLoginUrl;

    @Value("${app.frontend-home-url:http://localhost:5173/}")
    private String frontendHomeUrl;

    @GetMapping({"/", "/index", "/portal", "/portal/", "/portal/index"})
    public String index() {
        return "redirect:" + frontendHomeUrl;
    }

    @GetMapping({"/login/page", "/portal/login", "/portal/login/page"})
    public String loginPage() {
        return "redirect:" + frontendLoginUrl;
    }
}
