package com.wcw.xinyumall.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_category")
public class CategoryDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("name")
    private String name;
    @TableField("parent_id")
    private Long parentId;
    @TableField("path")
    private String path;
    @TableField(value = "sort",fill = FieldFill.INSERT)
    private Integer sort;
    @TableField("icon")
    private String icon;
    @TableField(value = "status",fill = FieldFill.INSERT)
    private Integer status;
    @TableLogic
    @TableField(value = "deleted",fill = FieldFill.INSERT)
    private Integer deleted;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField("level")
    private Integer level;
}
