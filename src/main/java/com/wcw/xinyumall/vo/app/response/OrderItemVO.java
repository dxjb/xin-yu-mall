package com.wcw.xinyumall.vo.app.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemVO {
    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private Integer productCount;
    private BigDecimal totalPrice;
    private String productCover;
}
