package com.wcw.xinyumall.controller.app;

import com.wcw.xinyumall.common.result.Result;
import com.wcw.xinyumall.service.AgentService;
import com.wcw.xinyumall.vo.app.request.AgentChatReqVO;
import com.wcw.xinyumall.vo.app.request.AgentNewChatReqVO;
import com.wcw.xinyumall.vo.app.request.AgentUpdateTitleReqVO;
import com.wcw.xinyumall.vo.app.response.AgentChatListRespVO;
import com.wcw.xinyumall.vo.app.response.AgentNewChatRespVO;
import com.wcw.xinyumall.vo.app.response.AgentSessionMessageRespVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@Slf4j
@RestController("appAgentController")
@RequestMapping("/app/agent")
@Validated
@Tag(name = "用户端智能体模块")
public class AgentController {

    @Resource
    private AgentService agentServiceImpl;

    @PostMapping("/newChat")
    public Result<AgentNewChatRespVO> newChat(@RequestBody @Validated AgentNewChatReqVO reqVO){
        log.info("开启新会话");
        AgentNewChatRespVO newChatVO = agentServiceImpl.getNewChat(reqVO);
        return Result.success(newChatVO);
    }

    @DeleteMapping("/{id}/delete")
    public Result<Void> deleteSession(@PathVariable("id") String sessionId){
        log.info("删除会话");
        agentServiceImpl.deleteSession(sessionId);
        return Result.success();
    }

    @PutMapping("/{id}/update")
    public Result<Void> updateSessionTitle(@PathVariable("id") String sessionId,
                                    @RequestBody @Validated AgentUpdateTitleReqVO reqVO){
        log.info("修改会话标题");
        agentServiceImpl.updateTitle(sessionId,reqVO);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<AgentChatListRespVO>> agentChatList(){
        log.info("获取会话列表");
        List<AgentChatListRespVO> agentChatList = agentServiceImpl.chatList();
        return Result.success(agentChatList);
    }

    @GetMapping("/{id}/memory")
    public Result<List<AgentSessionMessageRespVO>> getSessionMemory(@PathVariable("id") String sessionId){
        log.info("查看会话");
        List<AgentSessionMessageRespVO> messageRespVOS = agentServiceImpl.getSessionMemory(sessionId);
        return Result.success(messageRespVOS);
    }

    @PostMapping("/chat")
    public Flux<String> chatStream(@RequestBody @Validated AgentChatReqVO reqVO){
        log.info("开始对话");
        return agentServiceImpl.chatStream(reqVO);
    }
}
