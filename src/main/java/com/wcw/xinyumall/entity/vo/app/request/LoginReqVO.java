package com.wcw.xinyumall.entity.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LoginReqVO {
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^1[3-9]{2}\\d{8}$",message = "手机号格式错误")
    @Schema(title = "用户名")
    private String username;
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$",message = "密码格式错误")
    @Schema(title = "密码")
    private String password;
}
