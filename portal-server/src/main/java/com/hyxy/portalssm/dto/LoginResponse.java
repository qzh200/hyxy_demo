package com.hyxy.portalssm.dto;

import com.hyxy.portalssm.entity.Menu;
import com.hyxy.portalssm.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "登录响应")
public class LoginResponse {

    @Schema(description = "JWT令牌")
    private String token;

    @Schema(description = "用户信息")
    private User userInfo;

    @Schema(description = "菜单树")
    private List<Menu> menuList;

    @Schema(description = "权限标识列表")
    private List<String> permissions;
}
