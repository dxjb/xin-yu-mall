package com.wcw.xinyumall.entity.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CheckCodeReqVO {
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]{2}\\d{8}$",message = "手机号格式错误")
    @Schema(title = "手机号")
    private String phone;
}
