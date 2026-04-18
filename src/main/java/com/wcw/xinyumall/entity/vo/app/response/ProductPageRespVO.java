package com.wcw.xinyumall.entity.vo.app.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductPageRespVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private Long stock;
    private Long categoryId;
    private String cover;
    private Long sales;
}
