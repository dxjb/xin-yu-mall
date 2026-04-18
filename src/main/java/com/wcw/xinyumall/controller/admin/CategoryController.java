package com.wcw.xinyumall.controller.admin;

import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryStatusReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.CategoryUpdateReqVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryPageRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.CategoryTreeRespVO;
import com.wcw.xinyumall.service.admin.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminCategoryController")
@Slf4j
@Tag(name = "后台分类模块")
@RequestMapping("/admin/category")
@Validated
public class CategoryController {

    @Resource
    private CategoryService adminCategoryService;

    @GetMapping("/list")
    @Operation(summary = "获取分类列表")
    public Result<PageResult<CategoryPageRespVO>> pageCategory(@RequestParam(value = "pageNo", defaultValue = "1")@Min(value = 1, message = "页码不能小于1") Integer pageNo,
                                                               @RequestParam(value = "pageSize", defaultValue = "10")@Min(value = 5, message = "页大小不能小于5") Integer pageSize,
                                                               @RequestParam(value = "level",required = false)@Min(value = 0, message = "分类等级不能小于0") Integer level,
                                                               @RequestParam(value = "keyword",required = false)String  keyword,
                                                               @RequestParam(value = "status",required = false)@Min(value = 0, message = "状态不能小于0")@Max(value = 1, message = "状态不能大于1") Integer status) {
        log.info("分页获取分类列表: page={}, size={}", pageNo, pageSize);
        PageResult<CategoryPageRespVO> pageResult = adminCategoryService.pageCategory(pageNo, pageSize, level, keyword, status);
        return Result.success(pageResult);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取分类树")
    public Result<List<CategoryTreeRespVO>> getCategoryTree() {
        log.info("获取分类树");
        List<CategoryTreeRespVO> categoryTree = adminCategoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取分类详情")
    public Result<CategoryRespVO> getCategory(@PathVariable("id") @NotNull(message = "分类ID不能为空") @Min(value = 1, message = "分类ID不能小于1") Long id) {
        log.info("获取分类详情: id={}", id);
        CategoryRespVO categoryRespVO = adminCategoryService.getCategory(id);
        return Result.success(categoryRespVO);
    }

    @PostMapping("/add")
    @Operation(summary = "添加分类")
    public Result addCategory(@RequestBody @Validated CategoryAddReqVO categoryAddReqVO) {
        log.info("添加分类: {}", categoryAddReqVO);
        adminCategoryService.addCategory(categoryAddReqVO);
        return Result.success();
    }

    @PutMapping("/{id}/update")
    @Operation(summary = "修改分类")
    public Result updateCategory(@PathVariable("id") @Min(value = 1, message = "分类ID不能小于1") @NotNull(message = "分类ID不能为空") Long categoryId,
                                 @RequestBody @Validated CategoryUpdateReqVO categoryUpdateReqVO) {
        log.info("修改分类: {}", categoryUpdateReqVO);
        adminCategoryService.updateCategory(categoryId,categoryUpdateReqVO);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "修改分类状态")
    public Result updateCategoryStatus(@PathVariable("id") @Min(value = 1, message = "分类ID不能小于1") @NotNull(message = "分类ID不能为空") Long categoryId,
                                       @RequestBody @Validated CategoryStatusReqVO categoryStatusReqVO) {
        log.info("修改分类状态: id={}, status={}", categoryId, categoryStatusReqVO.getStatus());
        adminCategoryService.updateCategoryStatus(categoryId, categoryStatusReqVO);
        return Result.success();
    }

    @DeleteMapping("/{id}/delete")
    @Operation(summary = "删除分类")
    public Result deleteCategory(@PathVariable("id") @Min(value = 1, message = "分类ID不能小于1") @NotNull(message = "分类ID不能为空") Long categoryId) {
        log.info("删除分类: id={}", categoryId);
        adminCategoryService.deleteCategory(categoryId);
        return Result.success();
    }
}
