package com.wcw.xinyumall.entity.vo.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductUpdateReqVO {
    @NotBlank
    @Schema(title = "商品名称")
    private String name;
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0",message = "商品价格必须大于0",inclusive = false)
    @Schema(title = "商品价格")
    private BigDecimal price;
    @Schema(title = "商品库存")
    @NotNull(message = "商品库存不能为空")
    @Min(value = 0,message = "商品库存不能小于0")
    private Long stock;
    @Schema(title = "商品分类id")
    @NotNull(message = "商品分类id不能为空")
    @Min(value = 0,message = "商品分类id不能小于0")
    private Long categoryId;
    @Schema(title = "商品图片")
    private String cover;
    @Schema(title = "商品描述")
    private String description;
}
