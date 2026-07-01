package com.wcw.xinyumall.vo.app.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgentUpdateTitleReqVO {
    @NotBlank
    @Max(value = 30, message = "标题长度不能超过30字符")
    private String title;
}
