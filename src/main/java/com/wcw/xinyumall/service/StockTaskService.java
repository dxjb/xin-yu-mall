package com.wcw.xinyumall.service;

import com.wcw.xinyumall.common.message.StockTaskMessage;

import java.util.List;

public interface StockTaskService {

    /**
     * 重新发送库存扣减消息
     * @param msg
     */
    void resendDeduction(StockTaskMessage msg);

    /**
     * 重新发送释放库存消息
     * @param msg
     */
    void resendRelease(StockTaskMessage msg);

    /**
     * 扣库存
     * @param productIds
     * @param counts
     * @param deductNo
     */
    void deductStock(List<Long> productIds, List<String> counts, String deductNo);

    /**
     * 释放库存
     * @param productIds
     * @param counts
     * @param releaseNo
     */
    void releaseStock(List<Long> productIds, List<String> counts, String releaseNo);

    /**
     * 释放库存抵消扣减
     * @param orderNo
     * @param releaseNo
     * @param size
     * @return
     */
    boolean releaseOffsetDeduct(String orderNo,String releaseNo,Integer size);

    /**
     * 重建库存
     * @param productId
     */
    Integer stockRebuild(Long productId);
}
