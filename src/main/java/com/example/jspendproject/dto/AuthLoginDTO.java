package com.example.jspendproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "登录请求参数")
public class AuthLoginDTO {

    @Schema(description = "登录账号", example = "student001")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "登录密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度必须在6-32位")
    private String password;
}
