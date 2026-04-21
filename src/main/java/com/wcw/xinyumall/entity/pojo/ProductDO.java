package com.wcw.xinyumall.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_product")
public class ProductDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("name")
    private String name;
    @TableField("price")
    private BigDecimal price;
    @TableField(value = "stock",fill = FieldFill.INSERT)
    private Long stock;
    @TableField(value = "category_id",fill = FieldFill.INSERT)
    private Long categoryId;
    @TableField("cover")
    private String cover;
    @TableField(value = "status",fill = FieldFill.INSERT)
    private Integer status;
    @TableField("description")
    private String description;
    @TableLogic
    @TableField(value = "deleted",fill = FieldFill.INSERT)
    private Integer deleted;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField(value = "sales",fill = FieldFill.INSERT)
    private Long sales;
}
