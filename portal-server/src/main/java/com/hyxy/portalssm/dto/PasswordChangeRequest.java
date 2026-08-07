package com.hyxy.portalssm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordChangeRequest {

    @NotBlank(message = "原密码不可以为空")
    private String password;

    @NotBlank(message = "新密码不可以为空")
    private String password1;

    @NotBlank(message = "确认密码不可以为空")
    private String password2;
}
