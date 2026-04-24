package com.wcw.xinyumall.entity.dto;

import lombok.Data;

@Data
public class ProductPageDTO {
    private Integer pageNo;
    private Integer pageSize;
    private Long categoryId;
    private Long status;
    private String keyword;
    private Integer sort;
    private Integer desc;
    private Integer isAdmin;
}
