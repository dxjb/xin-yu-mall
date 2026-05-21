package com.wcw.xinyumall.controller.app;


import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.vo.app.request.OrderPayReqVO;
import com.wcw.xinyumall.vo.app.request.PayCallbackReqVO;
import com.wcw.xinyumall.service.PayOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController("appPayOrderController")
@Validated
@Slf4j
@Tag(name = "用户端订单支付模块")
@RequestMapping("/app/payOrder/")
public class PayOrderController {

    @Resource
    private PayOrderService payOrderServiceImpl;

    @PostMapping("/{orderNo}/pay")
    @Operation(summary = "订单支付")
    public Result<String> payOrder(@PathVariable String orderNo, @RequestBody @Validated OrderPayReqVO reqVO) {
        String payNo = payOrderServiceImpl.payOrder(orderNo, reqVO);
        return Result.success(payNo);
    }

    @PostMapping("/callback")
    @Operation(summary = "订单支付成功回调函数")
    public String payCallback(@RequestBody @Validated PayCallbackReqVO payCallbackReqVO) {
        return payOrderServiceImpl.payCallback(payCallbackReqVO);
    }
}
