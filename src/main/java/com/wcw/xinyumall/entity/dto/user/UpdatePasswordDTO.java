package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdatePasswordDTO {
    @Schema(description = "手机号")
    @NotBlank
    private String phone;
    @Schema(description = "新密码")
    @NotBlank
    private String newPassword;
    @Schema(description = "验证码")
    @NotBlank
    private String checkCode;
}
