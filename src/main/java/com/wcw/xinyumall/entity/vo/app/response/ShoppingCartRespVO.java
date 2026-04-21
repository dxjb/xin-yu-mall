package com.wcw.xinyumall.entity.vo.app.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCartRespVO {
    private Long id;
    private Long productId;
    private Integer count;
    private String productName;
    private String productCover;
    private BigDecimal productPrice;
}
