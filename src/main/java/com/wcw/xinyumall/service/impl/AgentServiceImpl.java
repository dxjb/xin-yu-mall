package com.wcw.xinyumall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wcw.xinyumall.client.AgentStreamClient;
import com.wcw.xinyumall.common.enums.ResultCodeEnum;
import com.wcw.xinyumall.common.exception.BusinessException;
import com.wcw.xinyumall.common.utils.ContextUtil;
import com.wcw.xinyumall.dto.ChatRequestDTO;
import com.wcw.xinyumall.entity.ChatMessageDO;
import com.wcw.xinyumall.entity.ChatSessionDO;
import com.wcw.xinyumall.mapper.AgentChatMessageMapper;
import com.wcw.xinyumall.mapper.AgentChatSessionMapper;
import com.wcw.xinyumall.service.AgentService;
import com.wcw.xinyumall.vo.app.request.AgentChatReqVO;
import com.wcw.xinyumall.vo.app.request.AgentNewChatReqVO;
import com.wcw.xinyumall.vo.app.request.AgentUpdateTitleReqVO;
import com.wcw.xinyumall.vo.app.response.AgentChatListRespVO;
import com.wcw.xinyumall.vo.app.response.AgentNewChatRespVO;
import com.wcw.xinyumall.vo.app.response.AgentSessionMessageRespVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.List;


@Slf4j
public class AgentServiceImpl implements AgentService {

    @Resource
    private AgentStreamClient agentStreamClient;
    @Resource
    private AgentChatSessionMapper agentChatSessionMapper;
    @Resource
    private AgentChatMessageMapper agentChatMessageMapper;

    /**
     * 新建会话
     * @param reqVO
     * @return
     */
    @Override
    public AgentNewChatRespVO getNewChat(AgentNewChatReqVO reqVO) {
        Long userId = ContextUtil.getUserId();
        String session_id = IdUtil.getSnowflakeNextIdStr();
        String title = reqVO.getTitle();
        ChatSessionDO chatSessionDO = new ChatSessionDO();
        chatSessionDO.setSessionId(session_id);
        chatSessionDO.setUserId(String.valueOf(userId));
        chatSessionDO.setTitle(title);
        int save = agentChatSessionMapper.insert(chatSessionDO);
        if (save==0){
            throw new BusinessException(ResultCodeEnum.CHAT_SESSION_ADD_FAIL);
        }
        AgentNewChatRespVO agentNewChatRespVO = new AgentNewChatRespVO();
        agentNewChatRespVO.setSessionId(session_id);
        agentNewChatRespVO.setTitle(title);
        return agentNewChatRespVO;
    }

    /**
     * 删除会话
     * @param sessionId
     */
    @Override
    public void deleteSession(String sessionId) {
        Long userId = ContextUtil.getUserId();
        LambdaQueryWrapper<ChatSessionDO> queryWrapper = new LambdaQueryWrapper<ChatSessionDO>()
                .eq(ChatSessionDO::getUserId, String.valueOf(userId))
                .eq(ChatSessionDO::getSessionId, sessionId);
        ChatSessionDO chatSessionDO = agentChatSessionMapper.selectOne(queryWrapper);
        if (chatSessionDO == null){
            throw new BusinessException(ResultCodeEnum.CHAT_SESSION_NOT_EXIST);
        }
        if (chatSessionDO.getDeleted()==1){
            throw new BusinessException(ResultCodeEnum.CHAT_SESSION_DELETED);
        }
        LambdaUpdateWrapper<ChatSessionDO> updateWrapper = new LambdaUpdateWrapper<ChatSessionDO>()
                .eq(ChatSessionDO::getSessionId, sessionId)
                .set(ChatSessionDO::getDeleted, 1);
        int remove = agentChatSessionMapper.update(updateWrapper);
        if (remove==0){
            throw new BusinessException(ResultCodeEnum.CHAT_SESSION_DELETE_FAIL);
        }
    }

    /**
     * 修改会话标题
     * @param sessionId
     * @param agentUpdateTitleReqVO
     */
    @Override
    public void updateTitle(String sessionId, AgentUpdateTitleReqVO agentUpdateTitleReqVO) {
        Long userId = ContextUtil.getUserId();
        LambdaQueryWrapper<ChatSessionDO> queryWrapper = new LambdaQueryWrapper<ChatSessionDO>()
                .eq(ChatSessionDO::getUserId, String.valueOf(userId))
                .eq(ChatSessionDO::getSessionId, sessionId)
                .eq(ChatSessionDO::getDeleted, 0);
        ChatSessionDO chatSessionDO = agentChatSessionMapper.selectOne(queryWrapper);
        if (chatSessionDO == null){
            throw new BusinessException(ResultCodeEnum.CHAT_SESSION_NOT_EXIST);
        }
        LambdaUpdateWrapper<ChatSessionDO> updateWrapper = new LambdaUpdateWrapper<ChatSessionDO>()
                .eq(ChatSessionDO::getSessionId, sessionId)
                .set(ChatSessionDO::getTitle, agentUpdateTitleReqVO.getTitle());
        int update = agentChatSessionMapper.update(updateWrapper);
        if (update==0){
            throw new BusinessException(ResultCodeEnum.CHAT_SESSION_UPDATE_FAIL);
        }
    }

    /**
     * 获取会话列表
     * @return
     */
    @Override
    public List<AgentChatListRespVO> chatList() {
        Long userId = ContextUtil.getUserId();
        LambdaQueryWrapper<ChatSessionDO> queryWrapper = new LambdaQueryWrapper<ChatSessionDO>()
                .eq(ChatSessionDO::getUserId, String.valueOf(userId))
                .eq(ChatSessionDO::getDeleted, 0)
                .orderByDesc(ChatSessionDO::getUpdateTime)
                .last("limit 10");
        List<ChatSessionDO> chatSessionDOS = agentChatSessionMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(chatSessionDOS, AgentChatListRespVO.class);
    }

    /**
     * 查看对话记录
     * @param sessionId
     * @return
     */
    @Override
    public List<AgentSessionMessageRespVO> getSessionMemory(String sessionId) {
        Long userId = ContextUtil.getUserId();
        String threadId = userId+":"+sessionId;
        LambdaQueryWrapper<ChatMessageDO> queryWrapper = new LambdaQueryWrapper<ChatMessageDO>()
                .eq(ChatMessageDO::getThreadId, threadId)
                .orderByAsc(ChatMessageDO::getCreateTime);
        List<ChatMessageDO> chatMessageDOS = agentChatMessageMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(chatMessageDOS, AgentSessionMessageRespVO.class);
    }

    /**
     * 开始对话
     * @param reqVO
     * @return
     */
    @Override
    public Flux<String> chatStream(AgentChatReqVO reqVO) {
        return Flux.defer(() -> {
            Long userId = ContextUtil.getUserId();
            String sessionId = reqVO.getSessionId();
            String userInput = reqVO.getUserInput();
            String threadId = userId+":"+sessionId;
            agentChatMessageMapper.saveMessage(threadId, "user", userInput);
            StringBuilder assistantAnswer = new StringBuilder();
            ChatRequestDTO chatRequestDTO = new ChatRequestDTO(String.valueOf(userId), sessionId, userInput);
            return agentStreamClient.chatStream(chatRequestDTO)
                    .doOnNext(chunk -> {
                        if (chunk == null || chunk.isBlank()) {
                            return;
                        }

                        if ("[DONE]".equals(chunk)) {
                            return;
                        }

                        assistantAnswer.append(chunk);
                    })
                    .doOnComplete(() -> {
                        String answer = assistantAnswer.toString();
                        if (!answer.isBlank()) {
                            agentChatMessageMapper.saveMessage(threadId, "assistant", answer);
                        }
                    })
                    .doOnError(e -> log.error("对话出现异常", e))
                    .onErrorMap(e -> new BusinessException(ResultCodeEnum.CHAT_ERROR));
        });
    }
}
