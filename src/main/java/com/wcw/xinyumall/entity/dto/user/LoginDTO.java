package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {
    @NotBlank
    @Schema(title = "用户名")
    private String username;
    @NotBlank
    @Schema(title = "密码")
    private String password;
}
