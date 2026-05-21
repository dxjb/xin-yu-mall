package com.wcw.xinyumall.vo.app.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class OrderConfirmRespVO {
    BigDecimal totalAmount;
    ReceiverConfirmVO receiver;
    List<ProductConfirmVO> orderItems;
    String orderNo;
}
