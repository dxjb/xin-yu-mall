package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Valid
public class RegisterRequest {
    @Schema(title = "手机号")
    @NotNull
    String phone;
    @Schema(title = "密码")
    @NotNull
    String password;
    @Schema(title = "验证码")
    @NotNull
    String checkCode;
}
