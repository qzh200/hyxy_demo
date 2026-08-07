package com.hyxy.portalssm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "绑定部门请求")
public class BindDeptRequest {
    @NotBlank(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long id;

    @NotBlank(message = "部门ID不能为空")
    @Schema(description = "部门ID")
    private Long deptId;
}
