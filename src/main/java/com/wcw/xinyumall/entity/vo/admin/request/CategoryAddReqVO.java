package com.wcw.xinyumall.entity.vo.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryAddReqVO {
    @Schema(title = "分类名称")
    @NotBlank(message = "分类名称不能为空")
    private String name;
    @Schema(title = "父级分类ID")
    @NotNull(message = "父级分类ID不能为空")
    @Min(value = 0, message = "父级分类ID不能小于0")
    private Long parentId;
    @Schema(title = "排序")
    @Min(value = 0, message = "优先级不能小于0")
    private Integer sort;
    @Schema(title = "图标")
    private String icon;
    @Schema(title = "状态")
    @Min(value = 0, message = "状态只能是启用和禁用")
    @Max(value = 1, message = "状态只能是启用和禁用")
    private Integer status;
}
