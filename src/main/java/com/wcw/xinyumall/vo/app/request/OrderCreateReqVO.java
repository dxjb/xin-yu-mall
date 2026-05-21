package com.wcw.xinyumall.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateReqVO {
    @NotNull(message = "收货人信息ID不能为空")
    @Min(value = 1L,message = "收货人信息ID不能小于1")
    @Schema(title = "收货人信息ID")
    private Long receiverId;
    @Schema(title = "备注")
    private String remark;
    @Schema(title = "购物车id")
    @NotNull(message = "购物车id不能为空")
    @NotEmpty(message = "购物车id不能为空")
    List<Long> shoppingCartIds;
    @Schema(title = "订单号")
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    @NotNull
    @Schema(title = "预确认订单返回的商品列表长度")
    private Integer size;
}
