package com.wcw.xinyumall.controller.app;

import com.wcw.xinyumall.common.Result;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.entity.vo.app.response.ShoppingCartRespVO;
import com.wcw.xinyumall.service.app.ShoppingCartService;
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
    private ShoppingCartService adminShoppingCartService;

    @PostMapping("/add")
    @Operation(summary = "添加购物车")
    public Result addShoppingCart(@RequestParam("productId") @NotNull @Min(value = 1L, message = "商品ID不能小于1") Long productId,
                                  @RequestParam("count") @NotNull @Min(value = 1, message = "添加商品数量不能小于1") Integer count){
        log.info("添加购物车: {}", productId);
        adminShoppingCartService.addShoppingCart(ContextUtil.getUserId(),productId, count);
        return Result.success();
    }

    @PostMapping("/{id}/increase")
    @Operation(summary = "购物车商品数量增加")
    public Result increaseCartCount(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId){
        log.info("购物车商品数量增加: {}", cartId);
        adminShoppingCartService.adjustCartCount(cartId,1);
        return Result.success();
    }

    @PostMapping("/{id}/decrease")
    @Operation(summary = "购物车商品数量减少")
    public Result decreaseCartCount(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId){
        log.info("购物车商品数量减少: {}", cartId);
        adminShoppingCartService.adjustCartCount(cartId,-1);
        return Result.success();
    }

    @PutMapping("/{id}/update")
    @Operation(summary = "指定修改购物车商品数量")
    public Result updateCartCount(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId,
                                 @RequestParam("count") @NotNull @Min(value = 0, message = "商品数量不能小于0") Integer count){
        log.info("指定修改购物车商品数量: {}", cartId);
        adminShoppingCartService.updateCartCount(cartId,count);
        return Result.success();
    }

    @DeleteMapping("/{id}/delete")
    @Operation(summary = "删除购物车商品")
    public Result deleteCart(@PathVariable("id") @NotNull @Min(value = 1L, message = "购物车ID不能小于1") Long cartId){
        log.info("删除购物车商品: {}", cartId);
        adminShoppingCartService.deleteShoppingCart(cartId);
        return Result.success();
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result clearCart(){
        log.info("清空购物车");
        adminShoppingCartService.clearCart(ContextUtil.getUserId());
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "获取购物车列表")
    public Result<List<ShoppingCartRespVO>> listCart(){
        log.info("获取购物车列表");
        return Result.success(adminShoppingCartService.listCart(ContextUtil.getUserId()));
    }

    @GetMapping("/summary")
    @Operation(summary = "购物车选中金额统计")
    public Result<BigDecimal> summaryCart(){
        log.info("购物车选中金额统计");
        return Result.success(adminShoppingCartService.summaryCart(ContextUtil.getUserId()));
    }
}
