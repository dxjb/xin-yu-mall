package com.wcw.xinyumall.controller.app;

import com.wcw.xinyumall.common.result.PageResult;
import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.vo.app.request.OrderConfirmReqVO;
import com.wcw.xinyumall.vo.app.request.OrderCreateReqVO;
import com.wcw.xinyumall.vo.app.response.OrderConfirmRespVO;
import com.wcw.xinyumall.vo.app.response.OrderPageRespVO;
import com.wcw.xinyumall.vo.app.response.OrderRespVO;
import com.wcw.xinyumall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController("appOrderController")
@Tag(name = "用户端订单模块")
@Slf4j
@Validated
@RequestMapping("/app/order")
public class OrderController {

    @Resource
    private OrderService orderServiceImpl;

    @PostMapping("/confirm")
    @Operation(summary = "订单确认")
    public Result<OrderConfirmRespVO> confirm(@RequestBody @Validated OrderConfirmReqVO reqVO) {
        log.info("订单确认: {}", reqVO);
        OrderConfirmRespVO confirm = orderServiceImpl.confirm(reqVO);
        return Result.success(confirm);
    }

    @PostMapping
    @Operation(summary = "创建订单")
    public Result<String> createOrder(@RequestBody @Validated OrderCreateReqVO orderCreateReqVO) {
        String orderNo = orderServiceImpl.createOrder(orderCreateReqVO);
        return Result.success(orderNo);
    }

    @GetMapping("/list")
    @Operation(summary = "订单列表")
    public Result<PageResult<OrderPageRespVO>> page(
            @RequestParam(value = "pageNo", defaultValue = "1") @Min(value = 1L, message = "页码不能小于1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") @Min(value = 5L, message = "页大小不能小于5") Integer pageSize,
            @RequestParam(value = "status", required = false)@Min(value = 0, message = "订单状态不能小于0")@Max(value = 4, message = "订单状态不能大于4") Integer status) {
        return Result.success(orderServiceImpl.pageOrder(pageNo, pageSize, status));
    }

    @GetMapping("/{orderNo}")
    @Operation(summary = "订单详情")
    public Result<OrderRespVO> getDetail(@PathVariable String orderNo) {
        return Result.success(orderServiceImpl.getDetail(orderNo,0));
    }

    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(@PathVariable String orderNo ) {
        orderServiceImpl.cancel(orderNo,0);
        return Result.success();
    }

}