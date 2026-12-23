package org.example.cmmaicodebacktend.core.handler;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.model.entity.User;
import org.example.cmmaicodebacktend.service.ChatHistoryService;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * 流处理器执行器
 */
@Slf4j
@Component
public class StreamHandlerExecutor {

    @Resource
    private JsonMessageStreamHandler jsonMessageStreamHandler;


    public Flux<String> doExecute(Flux<String> originFlux, ChatHistoryService chatHistoryService, long appId,User loginUser, CodeGenTypeEnum codeGenType){
        return switch (codeGenType){
            case VUE_PROJECT ->
                jsonMessageStreamHandler.handle(originFlux,chatHistoryService,appId,loginUser);
            case HTML,MULTI_FILE ->
                new SimpleTextStreamHandler().handle(originFlux,chatHistoryService,appId,loginUser);
        };
    }
}
