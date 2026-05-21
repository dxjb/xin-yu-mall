package com.wcw.xinyumall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("product_stock_log")
@Data
public class ProductStockLogDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("serial_no")
    private String serialNo;
    @TableField("product_id")
    private Long productId;
    @TableField("count")
    private Integer count;
    @TableField("status")
    private Integer status;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
