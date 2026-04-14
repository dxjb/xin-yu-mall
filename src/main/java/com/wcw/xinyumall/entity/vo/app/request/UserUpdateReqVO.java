package com.wcw.xinyumall.entity.vo.app.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;


//TODO:待完善
@Data
public class UserUpdateReqVO {
    @Schema(title = "昵称")
    @Length(min = 1,max = 50)
    private String nickName;
    @Schema(title = "性别")
    @Min(value = 0L,message = "性别信息错误")
    @Max(value = 2L,message = "性别信息错误")
    private Integer gender;
    @Schema(title = "头像")
    private String image;

}
