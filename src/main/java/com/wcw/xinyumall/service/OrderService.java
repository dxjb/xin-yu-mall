package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.common.result.PageResult;
import com.wcw.xinyumall.entity.OrderDO;
import com.wcw.xinyumall.vo.app.request.OrderConfirmReqVO;
import com.wcw.xinyumall.vo.app.request.OrderCreateReqVO;
import com.wcw.xinyumall.vo.app.response.OrderConfirmRespVO;
import com.wcw.xinyumall.vo.app.response.OrderPageRespVO;
import com.wcw.xinyumall.vo.app.response.OrderRespVO;

public interface OrderService extends IService<OrderDO> {
    /**
     * 创建订单
     * @param orderCreateReqVO
     * @return
     */
    String createOrder(OrderCreateReqVO orderCreateReqVO);

    /**
     * 订单确认
     * @param reqVO
     */
    OrderConfirmRespVO confirm(OrderConfirmReqVO reqVO);

    /**
     * 订单列表
     * @param pageNo
     * @param pageSize
     * @param status
     * @return
     */
    PageResult<OrderPageRespVO> pageOrder(Integer pageNo,Integer pageSize, Integer status);

    /**
     * 订单详情
     * @param orderNo
     * @param isAdmin
     * @return
     */
    OrderRespVO getDetail(String orderNo,Integer isAdmin);

    /**
     * 取消订单
     * @param orderNo
     * @param isAdmin
     */
    void cancel(String orderNo,Integer isAdmin);

}
