package com.hyxy.portalssm.controller;

import com.hyxy.portalssm.dto.LoginRequest;
import com.hyxy.portalssm.dto.LoginResponse;
import com.hyxy.portalssm.entity.User;
import com.hyxy.portalssm.security.LoginUser;
import com.hyxy.portalssm.service.MenuService;
import com.hyxy.portalssm.service.UserService;
import com.hyxy.portalssm.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Tag(name = "登录认证")
@RestController
@RequestMapping("/login")
@RequiredArgsConstructor
public class LoginController {

    private final UserService userService;
    private final MenuService menuService;

    @Operation(summary = "用户登录")
    @PostMapping("/admin")
    public Result login(@Valid @RequestBody LoginRequest request) {
        if (request == null)
            return Result.fail("请求信息不能为空");
        else if (request.getUsername() == null || request.getPassword() == null)
            return Result.fail("账号和密码不能为空");
        else {
            try {
                LoginResponse data = userService.login(request);
                return Result.ok(data, "登陆成功");
            } catch (BadCredentialsException e) {
                return Result.fail(400, "用户名或密码错误");
            } catch (Exception e) {
                return Result.fail(e.getMessage() != null ? e.getMessage() : "登录失败");
            }
        }
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result logout() {
        SecurityContextHolder.clearContext();
        return Result.ok("退出成功");
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/info")
    public Result info() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            return Result.fail(401, "未登录");
        }
        User user = loginUser.getUser();
        LoginResponse response = new LoginResponse();
        response.setUserInfo(user);
        response.setMenuList(menuService.selectMenuListByRoleId(user.getRoleId()));
        response.setPermissions(loginUser.getPermissions());
        return Result.ok(response, "查询成功");
    }
}
