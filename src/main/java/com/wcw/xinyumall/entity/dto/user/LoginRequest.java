package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Valid
public class LoginRequest {
    @NotNull
    @Schema(title = "用户名")
    public String username;
    @NotNull
    @Schema(title = "密码")
    public String password;
}
