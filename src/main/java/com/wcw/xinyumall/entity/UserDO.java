package com.wcw.xinyumall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_user")
public class UserDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("username")
    private String username;
    @TableField("nick_name")
    private String nickName;
    @TableField("password")
    private String password;
    @TableField("phone")
    private String phone;
    @TableField(value = "status",fill = FieldFill.INSERT)
    private Integer status;
    @TableField("role")
    private Integer role;
    @TableLogic
    @TableField(value = "deleted",fill = FieldFill.INSERT)
    private Integer deleted;
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableField(value = "gender",fill = FieldFill.INSERT)
    private Integer gender;
    @TableField("image")
    private String image;
}
