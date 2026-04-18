package com.wcw.xinyumall.controller.app;

import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.entity.vo.app.response.ChildrenCategoryRespVO;
import com.wcw.xinyumall.service.app.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController("appCategoryController")
@RequestMapping("/app/category")
@Validated
@Tag(name = "用户端分类模块")
public class CategoryController {

    @Resource
    private CategoryService appCategoryService;

    @GetMapping("/{parentId}/children")
    public Result<List<ChildrenCategoryRespVO>> getChildrenCategory(@PathVariable("parentId") @Min(value = 0L, message = "分类ID不能小于0") @NotNull(message = "分类ID不能为空") Long parentId){
        log.info("获取子分类: parentId={}", parentId);
        List<ChildrenCategoryRespVO> childrenCategorys = appCategoryService.getChildrenCategory(parentId);
        return Result.success(childrenCategorys);
    }
}
