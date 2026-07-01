package com.wcw.xinyumall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_chat_message")
public class ChatMessageDO {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField(value = "thread_id")
    private String threadId;
    @TableField(value = "role")
    private String role;
    @TableField(value = "content")
    private String content;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}