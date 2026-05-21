package com.wcw.xinyumall.vo.app.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductConfirmVO {
    Long productId;
    String productName;
    String productCover;
    Integer productCount;
    BigDecimal productPrice;
    BigDecimal totalPrice;
}
