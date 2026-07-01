package com.wcw.xinyumall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wcw.xinyumall.entity.ChatSessionDO;
import com.wcw.xinyumall.vo.app.request.AgentChatReqVO;
import com.wcw.xinyumall.vo.app.request.AgentNewChatReqVO;
import com.wcw.xinyumall.vo.app.request.AgentUpdateTitleReqVO;
import com.wcw.xinyumall.vo.app.response.AgentChatListRespVO;
import com.wcw.xinyumall.vo.app.response.AgentNewChatRespVO;
import com.wcw.xinyumall.vo.app.response.AgentSessionMessageRespVO;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public interface AgentService {
    /**
     * 新建会话
     * @param agentNewChatReqVO
     * @return
     */
    AgentNewChatRespVO getNewChat(AgentNewChatReqVO agentNewChatReqVO);

    /**
     * 删除会话
     * @param sessionId
     */
    void deleteSession(String sessionId);

    /**
     * 修改会话标题
     * @param sessionId
     * @param agentUpdateTitleReqVO
     */
    void updateTitle(String sessionId, AgentUpdateTitleReqVO agentUpdateTitleReqVO);

    /**
     * 获取会话列表
     * @return
     */
    List<AgentChatListRespVO> chatList();

    /**
     * 查看对话记录
     * @param sessionId
     * @return
     */
    List<AgentSessionMessageRespVO> getSessionMemory(String sessionId);

    /**
     * 开始对话
     * @param reqVO
     * @return
     */
    Flux<String> chatStream(AgentChatReqVO reqVO);
}
