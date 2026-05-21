package com.wcw.xinyumall.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.wcw.xinyumall.common.result.PageResult;
import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.dto.ProductPageDTO;
import com.wcw.xinyumall.entity.ProductDO;
import com.wcw.xinyumall.vo.admin.request.ProductAddReqVO;
import com.wcw.xinyumall.vo.admin.request.ProductUpdateReqVO;
import com.wcw.xinyumall.vo.admin.response.ProductPageRespVO;
import com.wcw.xinyumall.vo.admin.response.ProductRespVO;
import com.wcw.xinyumall.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
    private ProductService productServiceImpl;

    @PostMapping
    @Operation(summary = "添加商品")
    public Result<Void> addProduct(@RequestBody @Validated ProductAddReqVO productAddReqVO){
        log.info("添加商品: {}", productAddReqVO);
        productServiceImpl.addProduct(productAddReqVO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public Result<Void> deleteProduct(@PathVariable("id")@Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId){
        log.info("删除商品: {}", productId);
        productServiceImpl.deleteProduct(productId);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改商品")
    public Result<Void> updateProduct(@PathVariable("id") @Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId,
                                @RequestBody @Validated ProductUpdateReqVO  productUpdateReqVO){
        log.info("修改商品: {}", productUpdateReqVO);
        productServiceImpl.updateProduct(productId, productUpdateReqVO);
        return Result.success();
    }

    //TODO
    @GetMapping("/{id}")
    @Operation(summary = "获取商品信息")
    public Result<ProductRespVO> getProduct(@PathVariable("id") @Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId){
        log.info("获取商品: {}", productId);
        ProductDO product = productServiceImpl.getProduct(productId,1);
        return Result.success(BeanUtil.copyProperties(product, ProductRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "分页获取商品列表")
    public Result<PageResult<ProductPageRespVO>> pageProduct(@RequestParam(value = "pageNo", defaultValue = "1") @Min(value = 1, message = "页码不能小于1") Integer pageNo,
                                                             @RequestParam(value = "pageSize", defaultValue = "10") @Min(value = 5, message = "页大小不能小于5") Integer pageSize,
                                                             @RequestParam(value = "categoryId") @NotNull(message = "商品分类ID不能为空") @Min(value = 0L, message = "商品分类ID不能小于0") Long categoryId,
                                                             @RequestParam(value = "status", required = false) @Min(value = 0, message = "商品状态不能小于0") @Max(value = 1, message = "商品状态不能大于1") Long status,
                                                             @RequestParam(value = "keyword", required = false) String keyword,
                                                             @RequestParam(value = "sort",defaultValue = "1") Integer sort,
                                                             @RequestParam(value = "desc", defaultValue = "1")@Min(value = 0,message = "排序只能是升序或降序")@Max(value = 1,message = "排序只能是升序或降序") Integer desc){
        log.info("分页获取商品列表: page={}, size={}", pageNo, pageSize);
        ProductPageDTO productPageDTO = new ProductPageDTO();
        productPageDTO.setPageNo(pageNo);
        productPageDTO.setPageSize(pageSize);
        productPageDTO.setCategoryId(categoryId);
        productPageDTO.setStatus(status);
        productPageDTO.setKeyword(keyword);
        productPageDTO.setSort(sort);
        productPageDTO.setDesc(desc);
        productPageDTO.setIsAdmin(1);
        PageResult<ProductDO> pageResult = productServiceImpl.pageProduct(productPageDTO);
        return Result.success(new PageResult<>(pageResult.getTotal(),BeanUtil.copyToList(pageResult.getList(), ProductPageRespVO.class)));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "上下架商品")
    public Result<Void> updateProductStatus(@PathVariable("id") @Min(value = 1L, message = "商品ID不能小于1") @NotNull(message = "商品ID不能为空") Long productId){
        log.info("上下架商品: {}",productId);
        productServiceImpl.updateProductStatus(productId);
        return Result.success();
    }
}
