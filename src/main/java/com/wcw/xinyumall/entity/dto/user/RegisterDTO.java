package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterDTO {
    @Schema(title = "手机号")
    @NotBlank
    private String phone;
    @Schema(title = "密码")
    @NotBlank
    private String password;
    @Schema(title = "验证码")
    @NotBlank
    private String checkCode;
}
