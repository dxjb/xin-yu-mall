package com.wcw.xinyumall.entity.vo.admin.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryTreeRespVO {
    private Long id;
    private String name;
    private String icon;
    private List<CategoryTreeRespVO> children=new ArrayList<>();
}
