package com.wcw.xinyumall.vo.admin.response;

import lombok.Data;

@Data
public class CategoryPageRespVO {
    private Long id;
    private String name;
    private String icon;
    private Integer status;
    private Long level;
}
