package com.wcw.xinyumall.entity.vo.app.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRespVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private Long stock;
    private String cover;
    private String description;
    private Integer categoryId;
    private Long sales;

}
