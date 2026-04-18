package com.wcw.xinyumall.controller.app;


import com.wcw.xinyumall.common.PageResult;
import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.entity.vo.app.response.ProductPageRespVO;
import com.wcw.xinyumall.entity.vo.app.response.ProductRespVO;
import com.wcw.xinyumall.service.app.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController("appProductController")
@Slf4j
@RequestMapping("/app/product")
@Validated
@Tag(name = "用户端商品模块")
public class ProductController {

    @Resource
    private ProductService appProductService;

    @GetMapping("/list")
    @Operation(summary = "分页查询商品")
    public Result<PageResult<ProductPageRespVO>> pageProduct(@RequestParam(value = "pageNo", defaultValue = "1") @Min(value = 1L, message = "页码不能小于1") Integer pageNo,
                                                             @RequestParam(value = "pageSize", defaultValue = "10") @Min(value = 5L, message = "页大小不能小于5") Integer pageSize,
                                                             @RequestParam(value = "categoryId", required = false) @Min(value = 0L, message = "商品分类ID不能小于0") Long categoryId,
                                                             @RequestParam(value = "keyword", required = false) String keyword,
                                                             @RequestParam(value = "sort",defaultValue = "1") Integer sort,
                                                             @RequestParam(value = "desc", defaultValue = "1") @Pattern(regexp = "^[01]$", message = "排序方式只能是升序或降序") String desc) {
        log.info("分页查询商品: page={}, size={}", pageNo, pageSize);
        PageResult<ProductPageRespVO> pageResult = appProductService.pageProduct(pageNo, pageSize, categoryId, keyword,sort,Integer.valueOf(desc));
        return Result.success(pageResult);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "查询商品详情")
    public Result<ProductRespVO> getProduct(@PathVariable("id") @Min(value = 0L, message = "商品ID不能小于0") @NotNull(message = "商品ID不能为空") Long id) {
        log.info("查询商品详情: id={}", id);
         ProductRespVO product = appProductService.getProduct(id);
        return Result.success(product);
    }

}
