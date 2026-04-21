package com.wcw.xinyumall.entity.vo.app.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShoppingCartAddReqVO {
    @NotNull(message = "商品ID不能为空")
    @Min(value = 1L, message = "商品ID不能小于1")
    private Long productId;
    @NotNull(message = "商品数量不能为空")
    private Integer count;
}
