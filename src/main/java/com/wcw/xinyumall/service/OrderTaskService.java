package com.wcw.xinyumall.service;

import com.wcw.xinyumall.vo.app.request.PayCallbackReqVO;

public interface OrderTaskService {
    /**
     * 订单超时取消
     * @param orderNo
     */
    void cancelTimeoutOrder(String orderNo);

    /**
     * 支付成功更新订单
     * @param reqVO
     * @param orderId
     * @param payOrderId
     * @param payType
     */
    void paySuccessUpdateOrder(PayCallbackReqVO reqVO,Long orderId,Long payOrderId,Integer payType);

    /**
     * 支付重复退款
     * @param orderNo
     * @param payNo
     */
    void payRepeatRefund(String orderNo,String payNo);
}
