package com.wcw.xinyumall.entity.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


//TODO:待完善
@Data
public class UpdateDTO {
    @Schema(title = "昵称")
    @NotBlank
    private String nickName;
    @Schema(title = "性别")
    private Integer gender;
    @Schema(title = "头像")
    private String image;

}
