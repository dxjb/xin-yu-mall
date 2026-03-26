package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckCodeDTO {
    @NotBlank
    @Schema(title = "手机号")
    private String phone;
}
