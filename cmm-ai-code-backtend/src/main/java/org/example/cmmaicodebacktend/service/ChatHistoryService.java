package org.example.cmmaicodebacktend.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.example.cmmaicodebacktend.model.dto.chathistory.ChatHistoryQueryRequest;
import org.example.cmmaicodebacktend.model.entity.ChatHistory;
import org.example.cmmaicodebacktend.model.entity.User;

import java.time.LocalDateTime;

/**
 * 对话历史 服务层。
 *
 * @author HP
 */
public interface ChatHistoryService extends IService<ChatHistory> {

    /**
     * 新增对话历史
     * @param appId
     * @param message
     * @param messageType
     * @param userId
     * @return
     */
    public boolean addChatMessage(Long appId,String message,String messageType,Long userId);

    /**
     * 提供根据appId删除的方法
     * @param appId
     * @return
     */
    public boolean deleteByAppId(Long appId);

    /**
     * 获取查询包装类
     * @param chatHistoryQueryRequest
     * @return
     */
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest);

    /**
     * 获取查询包装类
     * @param appId
     * @param pageSize
     * @param lastCreateTime
     * @param loginUser
     * @return
     */
    public Page<ChatHistory> listAppChatHistoryByPage(Long appId, int pageSize, LocalDateTime lastCreateTime, User loginUser);

    /**
     * 对话记忆初始化时，加载对话历史到记忆中
     * @param appId
     * @param chatMemory
     * @param maxCount
     * @return
     */
    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory,int maxCount);
}
