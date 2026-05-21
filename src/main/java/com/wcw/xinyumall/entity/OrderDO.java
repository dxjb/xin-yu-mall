package com.wcw.xinyumall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tb_order")
public class OrderDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("order_no")
    private String orderNo;
    @TableField("user_id")
    private Long userId;
    @TableField("total_amount")
    private BigDecimal totalAmount;
    @TableField("pay_amount")
    private BigDecimal payAmount;
    @TableField(value = "order_status",fill = FieldFill.INSERT)
    private Integer orderStatus;
    @TableField(value = "pay_type")
    private Integer payType;
    @TableField("pay_time")
    private LocalDateTime payTime;
    @TableField("receiver_name")
    private String receiverName;
    @TableField("receiver_phone")
    private String receiverPhone;
    @TableField("receiver_address")
    private String receiverAddress;
    @TableField("remark")
    private String remark;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField(value = "deleted",fill = FieldFill.INSERT)
    @TableLogic
    private Integer deleted;
    @TableField(value = "expire_time")
    private LocalDateTime expireTime;
}
