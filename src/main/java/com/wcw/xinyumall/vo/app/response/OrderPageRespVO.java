package com.wcw.xinyumall.vo.app.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderPageRespVO {
    private String orderNo;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private String createTime;
    private Integer orderStatus;

}
