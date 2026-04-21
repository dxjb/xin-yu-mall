package com.wcw.xinyumall.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tb_shopping_cart")
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCartDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("product_id")
    private Long productId;
    @TableField("count")
    private Integer count;
    @TableField(value = "selected",fill = FieldFill.INSERT)
    private Integer selected;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField("product_name")
    private String productName;
    @TableField("product_cover")
    private String productCover;
    @TableField("product_price")
    private BigDecimal productPrice;
}
