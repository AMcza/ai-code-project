package org.example.cmmaicodebacktend.core.handler;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.ai.model.message.*;
import org.example.cmmaicodebacktend.ai.tools.BaseTool;
import org.example.cmmaicodebacktend.ai.tools.ToolManager;
import org.example.cmmaicodebacktend.constant.AppConstant;
import org.example.cmmaicodebacktend.core.builder.VueProjectBuilder;
import org.example.cmmaicodebacktend.model.entity.App;
import org.example.cmmaicodebacktend.model.entity.User;
import org.example.cmmaicodebacktend.model.enums.ChatHistoryMessageTypeEnum;
import org.example.cmmaicodebacktend.service.AppService;
import org.example.cmmaicodebacktend.service.ChatHistoryService;
import org.example.cmmaicodebacktend.service.ScreenshotService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * JSON消息流处理器
 * 处理VUE_PROJECT类型的复杂流式响应，包含工具调用信息。
 */
@Slf4j
@Component
public class JsonMessageStreamHandler {

    @Resource
    private VueProjectBuilder vueProjectBuilder;

    @Lazy
    @Resource
    private AppService appService;

    @Resource
    private ScreenshotService screenshotService;

    @Resource
    private ToolManager toolManager;

    public Flux<String> handle(Flux<String> originFlux, ChatHistoryService chatHistoryService, long appId, User loginUser){
        //收集数据用于生成后端记忆格式
        StringBuilder chatHistoryBuilder=new StringBuilder();
        //用于跟踪已经见过的工具ID,判断是否是第一次调用
        Set<String> seenToolIds=new HashSet<>();
        return originFlux.map(chunk->{
            //解析每个json消息块
            return handleJsonMessageChunk(chunk,chatHistoryBuilder,seenToolIds);
        }).filter(StrUtil::isNotEmpty)//过滤空字符
                .doOnComplete(()->{
                   //流式响应完成后，添加AI消息到对话历史
                   String aiResponse=chatHistoryBuilder.toString();
                   chatHistoryService.addChatMessage(appId,aiResponse, ChatHistoryMessageTypeEnum.AI.getValue(), loginUser.getId());
                   //同步构建Vue项目，确保预览时项目已就绪
                    String projectPath= AppConstant.CODE_OUTPUT_ROOT_DIR+"/vue_project_"+appId;
                    boolean buildSuccess = vueProjectBuilder.buildProject(projectPath);
                    //构建成功后自动部署，使前端可以直接预览
                    if (buildSuccess) {
                        autoDeployAfterBuild(appId, projectPath);
                    }
                })
                .doOnError(error->{
                    //如果AI回复失败，记录错误消息
                    String errorMessage="AI回复失败："+error.getMessage();
                    chatHistoryService.addChatMessage(appId,errorMessage, ChatHistoryMessageTypeEnum.AI.getValue(), loginUser.getId());
                });
    }

    /**
     * 构建成功后自动部署，使前端可以直接预览
     * @param appId 应用ID
     * @param projectPath 项目路径
     */
    private void autoDeployAfterBuild(long appId, String projectPath) {
        try {
            // 1. 获取应用信息
            App app = appService.getById(appId);
            if (app == null) {
                log.error("自动部署失败：应用不存在, appId={}", appId);
                return;
            }

            // 2. 获取或生成 deployKey
            String deployKey = app.getDeployKey();
            if (StrUtil.isBlank(deployKey)) {
                deployKey = RandomUtil.randomString(6);
            }

            // 3. 获取 dist 目录
            File distDir = new File(projectPath, "dist");
            if (!distDir.exists() || !distDir.isDirectory()) {
                log.error("自动部署失败：dist目录不存在, path={}", distDir.getAbsolutePath());
                return;
            }

            // 4. 复制 dist 目录到部署目录
            String deployDirPath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey;
            FileUtil.copyContent(distDir, new File(deployDirPath), true);
            log.info("自动部署成功：{}", deployDirPath);

            // 5. 更新应用的 deployKey 和部署时间
            App updateApp = new App();
            updateApp.setId(appId);
            updateApp.setDeployKey(deployKey);
            updateApp.setDeployedTime(LocalDateTime.now());
            appService.updateById(updateApp);
            log.info("应用deployKey已更新：appId={}, deployKey={}", appId, deployKey);

            // 6. 异步生成截图更新为应用封面
            String internalScreenshotUrl = String.format("%s/%s/", AppConstant.CODE_DEPLOY_INTERNAL_HOST, deployKey);
            generateAppScreenshotAsync(appId, internalScreenshotUrl);

        } catch (Exception e) {
            log.error("自动部署失败：appId={}, error={}", appId, e.getMessage(), e);
        }
    }

    /**
     * 异步生成截图并更新应用封面
     * @param appId 应用ID
     * @param appUrl 应用URL
     */
    private void generateAppScreenshotAsync(Long appId, String appUrl) {
        // 使用虚拟线程异步执行
        Thread.startVirtualThread(() -> {
            try {
                // 调用截图服务生成截图并上传
                String screenshotUrl = screenshotService.genenrateAndUploadScreenshot(appUrl);
                // 更新应用封面字段
                App updateApp = new App();
                updateApp.setId(appId);
                updateApp.setCover(screenshotUrl);
                boolean updated = appService.updateById(updateApp);
                if (updated) {
                    log.info("应用封面已更新：appId={}, coverUrl={}", appId, screenshotUrl);
                } else {
                    log.error("更新应用封面失败：appId={}", appId);
                }
            } catch (Exception e) {
                log.error("生成截图失败：appId={}, error={}", appId, e.getMessage(), e);
            }
        });
    }


    private String handleJsonMessageChunk(String chunk,StringBuilder chatHistoryBuilder, Set<String> seenToolIds){
        //解析json获取消息类型
        StreamMessage streamMessage= JSONUtil.toBean(chunk, StreamMessage.class);
        StreamMessageTypeEnum typeEnum=StreamMessageTypeEnum.getEnumByValue(streamMessage.getType());
        //如果消息类型为空，返回空字符串
        if(typeEnum==null){
            log.warn("未知消息类型：{}",chunk);
            return "";
        }
        switch (typeEnum){
            case AI_RESPONSE -> {
                AiResponseMessage aiMessage=JSONUtil.toBean(chunk,AiResponseMessage.class);
                String data=aiMessage.getData();
                //直接拼接响应
                chatHistoryBuilder.append(data);
                return data;
            }
            case TOOL_REQUEST -> {
                ToolRequestMessage toolRequestMessage=JSONUtil.toBean(chunk,ToolRequestMessage.class);
                String toolId=toolRequestMessage.getId();
                String toolName=toolRequestMessage.getName();

                //检查是否是第一次看到这个工具ID
                if(toolId!=null && !seenToolIds.contains(toolId)){
                    //第一次调用这个工具，记录ID并完整返回工具信息
                    seenToolIds.add(toolId);
                    //根据工具名称获取工具实例
                    BaseTool tool=toolManager.getTool(toolName);
                    return tool.generateToolRequestResponse();
                }else{
                    //不是第一次调用这个工具，直接返回空
                    return "";
                }
            }
            case TOOL_EXECUTED -> {
                ToolExecutedMessage toolExecutedMessage=JSONUtil.toBean(chunk,ToolExecutedMessage.class);
                String toolName=toolExecutedMessage.getName();
                JSONObject jsonObject=JSONUtil.parseObj(toolExecutedMessage.getArguments());
                //根据工具名称获取工具实例并生成相应的结果格式
                BaseTool tool=toolManager.getTool(toolName);
                String result=tool.generateToolExecutedResult(jsonObject);
                String output=String.format("\n\n%s\n\n",result);
                chatHistoryBuilder.append(output);
                return output;
            }
            default ->{
                log.error("不支持的消息类型：{}",typeEnum);
                return "";
            }

        }

    }
}
