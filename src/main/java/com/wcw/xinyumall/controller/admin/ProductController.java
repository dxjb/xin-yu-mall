package com.wcw.xinyumall.controller.admin;

import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.entity.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductStatusReqVO;
import com.wcw.xinyumall.entity.vo.admin.request.ProductUpdateReqVO;
import com.wcw.xinyumall.entity.vo.admin.response.ProductPageRespVO;
import com.wcw.xinyumall.entity.vo.admin.response.ProductRespVO;
import com.wcw.xinyumall.service.admin.ProductService;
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


@Slf4j
@RestController("adminProductController")
@RequestMapping("/admin/product")
@Tag(name = "后台商品模块")
@Validated
public class ProductController {

    @Resource
    private ProductService adminProductService;

    @PostMapping("/add")
    @Operation(summary = "添加商品")
    public Result addProduct(@RequestBody @Validated ProductAddReqVO productAddReqVO){
        log.info("添加商品: {}", productAddReqVO);
        adminProductService.addProduct(productAddReqVO);
        return Result.success();
    }

    @DeleteMapping("/{id}/delete")
    @Operation(summary = "删除商品")
    public Result deleteProduct(@PathVariable("id")@Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId){
        log.info("删除商品: {}", productId);
        adminProductService.deleteProduct(productId);
        return Result.success();
    }

    @PutMapping("/{id}/update")
    @Operation(summary = "修改商品")
    public Result updateProduct(@PathVariable("id") @Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId,
                                @RequestBody @Validated ProductUpdateReqVO  productUpdateReqVO){
        log.info("修改商品: {}", productUpdateReqVO);
        adminProductService.updateProduct(productId, productUpdateReqVO);
        return Result.success();
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "获取商品信息")
    public Result<ProductRespVO> getProduct(@PathVariable("id") @Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId){
        log.info("获取商品: {}", productId);
        ProductRespVO product = adminProductService.getProduct(productId);
        return Result.success(product);
    }

    @GetMapping("/list")
    @Operation(summary = "分页获取商品列表")
    public Result<PageResult<ProductPageRespVO>> pageProduct(@RequestParam(value = "pageNo", defaultValue = "1") @Min(value = 1, message = "页码不能小于1") Integer pageNo,
                                                             @RequestParam(value = "pageSize", defaultValue = "10") @Min(value = 5, message = "页大小不能小于5") Integer pageSize,
                                                             @RequestParam(value = "categoryId") @NotNull(message = "商品分类ID不能为空") @Min(value = 0L, message = "商品分类ID不能小于0") Long categoryId,
                                                             @RequestParam(value = "status", required = false) @Min(value = 0, message = "商品状态不能小于0") @Max(value = 1, message = "商品状态不能大于1") Long status,
                                                             @RequestParam(value = "name", required = false) String name){
        log.info("分页获取商品列表: page={}, size={}", pageNo, pageSize);
        PageResult<ProductPageRespVO> pageResult = adminProductService.pageProduct(pageNo, pageSize, categoryId, status, name);
        return Result.success(pageResult);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "上下架商品")
    public Result updateProductStatus(@RequestBody @Validated ProductStatusReqVO productStatusReqVO,@PathVariable("id") @Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId){
        log.info("上下架商品: {}", productStatusReqVO);
        adminProductService.updateProductStatus(productStatusReqVO, productId);
        return Result.success();
    }
}
