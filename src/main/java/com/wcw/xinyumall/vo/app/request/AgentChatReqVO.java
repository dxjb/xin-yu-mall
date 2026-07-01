package com.wcw.xinyumall.vo.app.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AgentChatReqVO {
    @NotNull
    private String sessionId;
    @NotNull
    @Max(value = 500, message = "用户输入长度不能超过500个字符")
    private String userInput;
}
