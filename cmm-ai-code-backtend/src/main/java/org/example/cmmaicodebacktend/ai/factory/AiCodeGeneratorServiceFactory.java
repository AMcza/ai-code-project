package org.example.cmmaicodebacktend.ai.factory;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.ai.tools.ToolManager;
import org.example.cmmaicodebacktend.ai.tools.oldtools.*;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;
import org.example.cmmaicodebacktend.ai.AiCodeGeneratorService;
import org.example.cmmaicodebacktend.service.ChatHistoryService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;


@Configuration
@Slf4j
public class AiCodeGeneratorServiceFactory {

    @Resource
    private ChatModel chatModel;

    @Resource
    @Qualifier("openAiStreamingChatModel")
    private StreamingChatModel openAiStreamingChatModel;

    @Resource
    @Qualifier("reasoningStreamingChatModel")
    private StreamingChatModel reasoningStreamingChatModel;

    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private ToolManager toolManager;
//    @Bean(name = "aiCodeGeneratorService")
//    public AiCodeGeneratorService aiCodeGeneratorService(){
//        return AiServices.create(AiCodeGeneratorService.class,chatModel);
//    }
    private final Cache<String,AiCodeGeneratorService> serviceCache= Caffeine.newBuilder()
        .maximumSize(1000)
        .expireAfterWrite(Duration.ofMinutes(30))
        .expireAfterAccess(Duration.ofMinutes(10))
        .removalListener((key, value, cause) -> {
            log.debug("AI 服务实例被移除，appId:{},原因:{}",key,cause);
        })
        .build();

    /**
     * 创建 AI 代码生成器服务
     *
     * @return
     */
    @Bean
    public AiCodeGeneratorService aiCodeGeneratorService() {
        return getAiCodeGeneratorService(0);
    }


    public AiCodeGeneratorService getAiCodeGeneratorService(long appId){
        return getAiCodeGeneratorService(appId, CodeGenTypeEnum.MULTI_FILE);
    }

    public AiCodeGeneratorService getAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenTypeEnum){
        String cacheKey=buildCacheKey(appId,codeGenTypeEnum);
        return serviceCache.get(cacheKey,key->createAiCodeGeneratorService(appId,codeGenTypeEnum));
    }

    /**
     * 创建ai
     * @param appId
     * @return
     */
    public AiCodeGeneratorService createAiCodeGeneratorService(long appId) {
        //根据appId构建独立的对话记忆
        MessageWindowChatMemory chatMemory=MessageWindowChatMemory
                .builder()
                .id(appId)
                .chatMemoryStore(redisChatMemoryStore)
                .maxMessages(20)
                .build();
          //1.内置隔离机制--chatMemoryProvider实现
//        return AiServices.builder(AiCodeGeneratorService.class)
//                .chatModel(chatModel)
//                .streamingChatModel(streamingChatModel)
//                //根据id构建独立的对话记忆
//                .chatMemoryProvider(memoryId-> MessageWindowChatMemory
//                        .builder()
//                        .id(memoryId)
//                        .chatMemoryStore(redisChatMemoryStore)
//                        .maxMessages(20)
//                        .build())
//                .build();
        //从数据库加载历史对话记忆
        chatHistoryService.loadChatHistoryToMemory(appId,chatMemory,20);
        //2.AI Service隔离实现
        return AiServices.builder(AiCodeGeneratorService.class)
                .chatModel(chatModel)
                .streamingChatModel(openAiStreamingChatModel)
                .chatMemory(chatMemory)
                .build();
    }

    /**
     * 创建ai(扩展vue项目)
     * @param appId
     * @param codeGenTypeEnum
     * @return
     */
    private AiCodeGeneratorService createAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenTypeEnum){
        //根据appId构建独立的对话记忆
        MessageWindowChatMemory chatMemory=MessageWindowChatMemory
                .builder()
                .id(appId)
                .chatMemoryStore(redisChatMemoryStore)
                .maxMessages(20)
                .build();
        //从数据库加载历史对话的记忆中
        chatHistoryService.loadChatHistoryToMemory(appId,chatMemory,20);
        //根据代码生成类型选择不同模型配置
        return switch (codeGenTypeEnum){
            //Vue项目生成使用推理模型
            case VUE_PROJECT->AiServices.builder(AiCodeGeneratorService.class)
                    .streamingChatModel(reasoningStreamingChatModel)
                    .chatMemoryProvider(memoryId-> chatMemory)
                    .tools(
                            new FileWriteTool(),
                            new FileDeleteTool(),
                            new FileReadTool(),
                            new FileDirReadTool(),
                            new FileModifyTool()
                    )
                    // 设置最大工具调用次数，防止无限循环
                    .maxSequentialToolsInvocations(10)
                    // 处理幻觉工具名称（模型调用了不存在的工具）
                    .hallucinatedToolNameStrategy(toolExecutionRequest -> ToolExecutionResultMessage.from(
                            toolExecutionRequest,"Error: there is no tool called "+toolExecutionRequest.name()
                    ))
                    .build();
            case HTML,MULTI_FILE -> AiServices.builder(AiCodeGeneratorService.class)
                    .chatModel(chatModel)
                    .streamingChatModel(openAiStreamingChatModel)
                    .chatMemory(chatMemory)
                    .build();
            default-> throw new BusinessException(ErrorCode.SYSTEM_ERROR,"不支持的代码生成类型："+codeGenTypeEnum.getValue());
        };
    }

    /**
     * 构建缓存键
     * @param appId
     * @param codeGenTypeEnum
     * @return
     */
    private String buildCacheKey(long appId, CodeGenTypeEnum codeGenTypeEnum){
        return appId+"_"+codeGenTypeEnum.getValue();
    }
}
