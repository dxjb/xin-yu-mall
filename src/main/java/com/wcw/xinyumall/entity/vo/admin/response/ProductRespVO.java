package com.wcw.xinyumall.entity.vo.admin.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductRespVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private Long stock;
    private Long categoryId;
    private String cover;
    private Integer status;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Long sales;
}
