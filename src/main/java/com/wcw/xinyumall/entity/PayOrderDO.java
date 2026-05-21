package com.wcw.xinyumall.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class PayOrderDO {
    @TableId(type = IdType.AUTO)
    Long id;
    @TableField(value = "pay_no")
    String payNo;
    @TableField(value = "order_no")
    String orderNo;
    @TableField(value = "user_id")
    Long userId;
    @TableField(value = "amount")
    BigDecimal amount;
    @TableField(value = "status")
    Integer status; // 0未支付 1支付中 2支付成功 3支付失败 4 退款
    @TableField(value = "pay_type")
    Integer payType;
    @TableField(value = "third_trade_no")
    String thirdTradeNo;
    @TableField(value = "pay_time")
    LocalDateTime payTime;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    LocalDateTime updateTime;
}
