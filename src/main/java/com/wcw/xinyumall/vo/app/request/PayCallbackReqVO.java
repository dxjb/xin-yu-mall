package com.wcw.xinyumall.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class PayCallbackReqVO {
    @NotBlank
    @Schema(title = "支付单号")
    private String payNo;
    @NotBlank
    @Schema(title = "第三方支付单号")
    private String tradeNo;
    @NotNull
    @Schema(title = "支付状态")
    private Integer status;
    @NotBlank
    @Schema(title = "签名")
    private String sign;
    @NotNull
    @Schema(title = "支付金额")
    BigDecimal amount;
    @NotNull
    @Schema(title = "支付时间")
    LocalDateTime payTime;
}
