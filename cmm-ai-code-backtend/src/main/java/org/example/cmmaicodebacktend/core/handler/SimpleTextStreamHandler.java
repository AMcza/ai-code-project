package org.example.cmmaicodebacktend.core.handler;

import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.model.entity.User;
import org.example.cmmaicodebacktend.model.enums.ChatHistoryMessageTypeEnum;
import org.example.cmmaicodebacktend.service.ChatHistoryService;
import reactor.core.publisher.Flux;

/**
 * 简单文本流处理器
 * 处理HTML和MULTI_FILE
 */
@Slf4j
public class SimpleTextStreamHandler {

    public Flux<String> handle(Flux<String> originFlux, ChatHistoryService chatHistoryService, long appId, User loginUser){
        StringBuilder aiResponseBuilder=new StringBuilder();
        return originFlux.map(chunk->{
            //收集AI响应内容
            aiResponseBuilder.append(chunk);
            return chunk;
        }).doOnComplete(()->{
           //流式响应完成后，添加AI消息到对话历史
           String aiResponse=aiResponseBuilder.toString();
           chatHistoryService.addChatMessage(appId,aiResponse, ChatHistoryMessageTypeEnum.AI.getValue(), loginUser.getId());
        }).doOnError(error->{
            //如果AI回复失败，记录错误消息
            String errorMessage="AI回复失败："+error.getMessage();
            chatHistoryService.addChatMessage(appId,errorMessage, ChatHistoryMessageTypeEnum.AI.getValue(), loginUser.getId());
        });
    }
}
