package com.hyxy.portalssm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "登录请求")
public class LoginRequest {

    @NotBlank(message = "请输入账号")
    @Schema(description = "用户名", example = "admin")
    private String username;

    @NotBlank(message = "请输入密码")
    @Schema(description = "密码", example = "123456")
    private String password;
}
