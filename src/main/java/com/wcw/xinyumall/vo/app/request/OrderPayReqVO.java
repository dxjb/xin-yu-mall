package com.wcw.xinyumall.vo.app.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderPayReqVO {
    @NotNull
    @Min(value = 1L, message = "支付类型不能小于1")
    @Max(value = 2, message = "支付类型不能大于2")
    private Integer payType;
    @NotBlank
    private String token;
}
