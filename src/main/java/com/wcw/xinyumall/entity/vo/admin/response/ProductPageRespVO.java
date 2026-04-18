package com.wcw.xinyumall.entity.vo.admin.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductPageRespVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private Long stock;
    private Long categoryId;
    private Integer status;
    private String cover;
}
