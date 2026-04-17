package com.wcw.xinyumall.entity.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PasswordUpdateReqVO {
    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]{2}\\d{8}$", message = "手机号格式错误")
    @NotBlank(message = "手机号不能为空")
    private String phone;
    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$", message = "密码格式错误")
    private String newPassword;
    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "^\\d{6}$", message = "验证码格式错误")
    private String checkCode;
}
