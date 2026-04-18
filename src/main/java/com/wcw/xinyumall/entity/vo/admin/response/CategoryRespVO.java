package com.wcw.xinyumall.entity.vo.admin.response;

import lombok.Data;

@Data
public class CategoryRespVO {
    private Long id;
    private String name;
    private Long parentId;
    private String icon;
    private Integer sort;
    private Integer status;
    private Integer level;
}
