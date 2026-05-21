package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.PayOrderDO;
import com.wcw.xinyumall.vo.app.request.OrderPayReqVO;
import com.wcw.xinyumall.vo.app.request.PayCallbackReqVO;

public interface PayOrderService extends IService<PayOrderDO> {

    /**
     * 订单支付
     * @param orderNo
     * @param reqVO
     */
    String payOrder(String orderNo, OrderPayReqVO reqVO);

    /**
     * 支付回调
     * @param reqVO
     */
    String payCallback(PayCallbackReqVO reqVO);

}
