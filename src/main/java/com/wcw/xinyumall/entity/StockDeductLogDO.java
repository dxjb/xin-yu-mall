package com.wcw.xinyumall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("stock_deduct_log")
public class StockDeductLogDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("deduct_no")
    private String deductNo;
    @TableField("status")
    private Integer status;
    @TableField("try_count")
    private Integer tryCount;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField("message_body")
    private String messageBody;
    @TableField("order_no")
    private String orderNo;
}
