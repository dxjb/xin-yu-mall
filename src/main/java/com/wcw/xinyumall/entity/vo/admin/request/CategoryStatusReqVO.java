package com.wcw.xinyumall.entity.vo.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryStatusReqVO {
    @NotNull
    @Schema(title = "状态")
    @Min(value = 0, message = "状态只能是启用和禁用")
    @Max(value = 1, message = "状态只能是启用和禁用")
    private Integer status;

}
