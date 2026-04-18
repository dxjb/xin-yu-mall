package com.wcw.xinyumall.entity.vo.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ProductStatusReqVO {
    @Schema(name = "商品状态")
    @NotNull
    @Min(value = 0L, message = "商品状态只能是上架或下架")
    @Max(value = 1L, message = "商品状态只能是上架或下架")
    private Integer status;
}
