package com.wcw.xinyumall.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderConfirmReqVO {
    @NotEmpty(message = "购物车信息ID不能为空")
    @Schema(title = "购物车信息ID")
    private List<Long> shoppingCartIds;
}
