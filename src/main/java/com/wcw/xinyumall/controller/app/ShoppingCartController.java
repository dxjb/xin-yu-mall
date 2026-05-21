package com.wcw.xinyumall.controller.app;

import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.vo.app.response.ShoppingCartRespVO;
import com.wcw.xinyumall.service.ShoppingCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "用户端购物车模块")
@RestController("appShoppingCartController")
@Validated
@Slf4j
@RequestMapping("/app/shoppingCart")
public class ShoppingCartController {

    @Resource
    private ShoppingCartService shoppingCartServiceImpl;

    @PostMapping
    @Operation(summary = "添加购物车")
    public Result<Void> addShoppingCart(@RequestParam("productId") @NotNull @Min(value = 1L, message = "商品ID不能小于1") Long productId,
                                  @RequestParam("count") @NotNull @Min(value = 1, message = "添加商品数量不能小于1") Integer count){
        log.info("添加购物车: {}", productId);
        shoppingCartServiceImpl.addShoppingCart(productId, count);
        return Result.success();
    }

    @PostMapping("/{id}/increase")
    @Operation(summary = "购物车商品数量增加")
    public Result<Void> increaseCartCount(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId){
        log.info("购物车商品数量增加: {}", cartId);
        shoppingCartServiceImpl.adjustCartCount(cartId,1);
        return Result.success();
    }

    @PostMapping("/{id}/decrease")
    @Operation(summary = "购物车商品数量减少")
    public Result<Void> decreaseCartCount(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId){
        log.info("购物车商品数量减少: {}", cartId);
        shoppingCartServiceImpl.adjustCartCount(cartId,-1);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "指定修改购物车商品数量")
    public Result<Void> updateCartCount(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId,
                                 @RequestParam("count") @NotNull @Min(value = 0, message = "商品数量不能小于0") Integer count){
        log.info("指定修改购物车商品数量: {}", cartId);
        shoppingCartServiceImpl.updateCartCount(cartId,count);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除购物车商品")
    public Result<Void> deleteCart(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId){
        log.info("删除购物车商品: {}", cartId);
        shoppingCartServiceImpl.deleteShoppingCart(cartId);
        return Result.success();
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result<Void> clearCart(){
        log.info("清空购物车");
        shoppingCartServiceImpl.clearCart();
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "获取购物车列表")
    public Result<List<ShoppingCartRespVO>> listCart(){
        log.info("获取购物车列表");
        return Result.success(shoppingCartServiceImpl.listCart());
    }

    @GetMapping("/summary")
    @Operation(summary = "购物车选中金额统计")
    public Result<BigDecimal> summaryCart(){
        log.info("购物车选中金额统计");
        return Result.success(shoppingCartServiceImpl.summaryCart());
    }
}
