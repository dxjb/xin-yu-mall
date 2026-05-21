package com.wcw.xinyumall.common.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MockPayMessage {
    private String payNo;
    private BigDecimal amount;
    private String callbackUrl;
    private String sign;
}
