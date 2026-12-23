package org.example.cmmaicodebacktend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.ai.AiCodeGenTypeRoutingService;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.constant.AppConstant;
import org.example.cmmaicodebacktend.core.AiCodeGeneratorFacade;
import org.example.cmmaicodebacktend.core.builder.VueProjectBuilder;
import org.example.cmmaicodebacktend.core.handler.StreamHandlerExecutor;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;
import org.example.cmmaicodebacktend.exception.ThrowUtils;
import org.example.cmmaicodebacktend.model.dto.app.AppAddRequest;
import org.example.cmmaicodebacktend.model.dto.app.AppQueryRequest;
import org.example.cmmaicodebacktend.model.entity.App;
import org.example.cmmaicodebacktend.mapper.AppMapper;
import org.example.cmmaicodebacktend.model.entity.User;
import org.example.cmmaicodebacktend.model.enums.ChatHistoryMessageTypeEnum;
import org.example.cmmaicodebacktend.model.vo.AppStatisticsVO;
import org.example.cmmaicodebacktend.model.vo.AppVO;
import org.example.cmmaicodebacktend.model.vo.UserVO;
import org.example.cmmaicodebacktend.service.AppService;
import org.example.cmmaicodebacktend.service.ChatHistoryService;
import org.example.cmmaicodebacktend.service.ScreenshotService;
import org.example.cmmaicodebacktend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 应用 服务层实现。
 *
 * @author HP
 */
@Service
@Slf4j
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {

    @Resource
    private UserService userService;

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Resource
    private AiCodeGenTypeRoutingService aiCodeGenTypeRoutingService;

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private StreamHandlerExecutor streamHandlerExecutor;

    @Resource
    private VueProjectBuilder vueProjectBuilder;

    @Resource
    private ScreenshotService screenshotService;

    @Override
    public AppVO getAppVO(App app) {
        if (app == null) {
            return null;
        }
        AppVO appVO = new AppVO();
        BeanUtil.copyProperties(app, appVO);
        // 关联查询用户信息
        Long userId = app.getUserId();
        if (userId != null) {
            User user = userService.getById(userId);
            UserVO userVO = userService.getUserVO(user);
            appVO.setUser(userVO);
        }
        return appVO;
    }

    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        if (appQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = appQueryRequest.getId();
        String appName = appQueryRequest.getAppName();
        String cover = appQueryRequest.getCover();
        String initPrompt = appQueryRequest.getInitPrompt();
        String codeGenType = appQueryRequest.getCodeGenType();
        String deployKey = appQueryRequest.getDeployKey();
        Integer priority = appQueryRequest.getPriority();
        Long userId = appQueryRequest.getUserId();
        String sortField = appQueryRequest.getSortField();
        String sortOrder = appQueryRequest.getSortOrder();
        return QueryWrapper.create()
                .eq("id", id)
                .like("appName", appName)
                .like("cover", cover)
                .like("initPrompt", initPrompt)
                .eq("codeGenType", codeGenType)
                .eq("deployKey", deployKey)
                .eq("priority", priority)
                .eq("userId", userId)
                .orderBy(sortField, "ascend".equals(sortOrder));
    }

    @Override
    public List<AppVO> getAppVOList(List<App> appList) {
        if (CollUtil.isEmpty(appList)) {
            return new ArrayList<>();
        }
        // 批量获取用户信息，避免 N+1 查询问题
        Set<Long> userIds = appList.stream()
                .map(App::getUserId)
                .collect(Collectors.toSet());
        Map<Long, UserVO> userVOMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, userService::getUserVO));
        return appList.stream().map(app -> {
            AppVO appVO = getAppVO(app);
            UserVO userVO = userVOMap.get(app.getUserId());
            appVO.setUser(userVO);
            return appVO;
        }).collect(Collectors.toList());
    }


    //todo v1:不完整vue项目
//    @Override
//    public Flux<String> chatToGenCode(Long appId, String message, User loginUser) {
//        //1.参数校验
//        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用Id不能为空");
//        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "用户消息不能为空");
//        //2.查询应用信息
//        App app = this.getById(appId);
//        ThrowUtils.throwIf(app == null, ErrorCode.PARAMS_ERROR, "应用不存在");
//        //3.验证用户是否有权限访问该应用，仅本人可以生成代码
//        if (!app.getUserId().equals(loginUser.getId())) {
//            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问该应用");
//        }
//        //4.获取应用的代码生成类型
//        String codeGenTypeStr = app.getCodeGenType();
//        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenTypeStr);
//        if (codeGenTypeEnum == null) {
//            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型:" + codeGenTypeStr);
//        }
//        //5.通过校验后，添加用户信息到对话历史
//        chatHistoryService.addChatMessage(appId,message, ChatHistoryMessageTypeEnum.USER.getValue(), loginUser.getId());
//
//        //6.调用ai生成代码(流式)
//        Flux<String> contentFlux=aiCodeGeneratorFacade.generateAndSaveCodeStream(message,codeGenTypeEnum,appId);
//
//        //7.收集AI响应内容并在完成后记录到对话历史
//        StringBuilder aiResponseBuilder=new StringBuilder();
//        return contentFlux.map(
//                chunk->{
//                    //收集AI响应内容
//                    aiResponseBuilder.append(chunk);
//                    return chunk;
//                }).doOnComplete(()->{
//                  //流式响应完成后，添加ai消息到对话历史
//                  String aiResponse=aiResponseBuilder.toString();
//                  if(StrUtil.isNotBlank(aiResponse)){
//                      chatHistoryService.addChatMessage(appId,aiResponse,ChatHistoryMessageTypeEnum.AI.getValue(),loginUser.getId());
//                  }
//                }).doOnError(error->{
//                    //如果AI回复失败，也要记录错误信息
//                    String errorMessage="AI回复失败："+error.getMessage();
//                    chatHistoryService.addChatMessage(appId,errorMessage,ChatHistoryMessageTypeEnum.AI.getValue(), loginUser.getId());
//        });
//    }


    public Flux<String> chatToGenCode(Long appId, String message, User loginUser) {
        //1.参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用Id不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "用户消息不能为空");
        //2.查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.PARAMS_ERROR, "应用不存在");
        //3.验证用户是否有权限访问该应用，仅本人可以生成代码
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问该应用");
        }
        //4.获取应用的代码生成类型
        String codeGenTypeStr = app.getCodeGenType();
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenTypeStr);
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型:" + codeGenTypeStr);
        }
        //5.通过校验后，添加用户信息到对话历史
        chatHistoryService.addChatMessage(appId,message, ChatHistoryMessageTypeEnum.USER.getValue(), loginUser.getId());

        //6.调用ai生成代码(流式)
        Flux<String> contentFlux=aiCodeGeneratorFacade.generateAndSaveCodeStream(message,codeGenTypeEnum,appId);

        //7.收集AI响应内容并在完成后记录到对话历史
        StringBuilder aiResponseBuilder=new StringBuilder();
        return streamHandlerExecutor.doExecute(contentFlux,chatHistoryService,appId,loginUser,codeGenTypeEnum);
    }

    @Override
    public String deployApp(Long appId, User loginUser) {
        //1.参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用id不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR, "用户未登录");

        //2.查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");

        //3.验证用户是否有权限部署该应用，仅本人可以部署
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限部署该应用");
        }

        //4.检查是否已有deployKey
        String deployKey = app.getDeployKey();
        //没有则生成6位deployKey(大小写字母+数字)
        if (StrUtil.isBlank(deployKey)) {
            deployKey = RandomUtil.randomString(6);
        }
        //5.获取代码生成类型，构建源目录路径
        String codeGenType = app.getCodeGenType();
        String sourceDirName = codeGenType + "_" + appId;
        String sourceDirPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + sourceDirName;
        //6.检查源目录是否存在
        File sourceDir = new File(sourceDirPath);
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "源目录不存在");
        }

        //扩展：vue项目特殊处理
        CodeGenTypeEnum codeGenTypeEnum=CodeGenTypeEnum.getEnumByValue(codeGenType);
        if(codeGenTypeEnum==CodeGenTypeEnum.VUE_PROJECT){
            //Vue项目构建
            boolean buildSuccess=vueProjectBuilder.buildProject(sourceDirPath);
            ThrowUtils.throwIf(!buildSuccess, ErrorCode.SYSTEM_ERROR, "Vue项目构建失败");
            //检查dist目录
            File distDir=new File(sourceDirPath,"dist");
            ThrowUtils.throwIf(!distDir.exists() || !distDir.isDirectory(), ErrorCode.SYSTEM_ERROR, "Vue项目构建完成但是未生产dist目录");
            //将dist目录作为源目录
            sourceDir=distDir;
            log.info("Vue项目构建完成，将部署dist目录：{}",distDir.getAbsolutePath());
        }

        //7.调用部署服务部署应用
        String deployDirpath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey;
        try {
            FileUtil.copyContent(sourceDir, new File(deployDirpath), true);

        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "部署失败:" + e.getMessage());
        }
        //8.更新应用的deploykey和部署时间
        App updateApp = new App();
        updateApp.setId(appId);
        updateApp.setDeployKey(deployKey);
        updateApp.setDeployedTime(LocalDateTime.now());
        boolean updateResult = this.updateById(updateApp);
        ThrowUtils.throwIf(!updateResult, ErrorCode.OPERATION_ERROR, "更新应用部署信息失败");
        //9.返回可访问的url（对外暴露地址）
        String appDeloyUrl=String.format("%s/%s/", AppConstant.CODE_DEPLOY_HOST, deployKey);
        //10.异步生成截图更新为应用封面（使用内部地址，含端口和 context-path，否则 ChromeDriver 访问 localhost:80 会连接拒绝）
        String internalScreenshotUrl=String.format("%s/%s/", AppConstant.CODE_DEPLOY_INTERNAL_HOST, deployKey);
        generateAppScreenshotAsync(appId,internalScreenshotUrl);
        return appDeloyUrl;
    }
    public void generateAppScreenshotAsync(Long appId,String appUrl){
        //使用虚拟线程异步执行
        Thread.startVirtualThread(()->{
           //调用截图服务生成截图并上传
            String screenshotUrl=screenshotService.genenrateAndUploadScreenshot(appUrl);
            //更新应用封面字段
            App updateApp=new App();
            updateApp.setId(appId);
            updateApp.setCover(screenshotUrl);
            boolean updated=this.updateById(updateApp);
            ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "更新应用封面失败");
        });
    }


    /**
     * 删除应用时关联删除对话历史
     * @param id
     * @return
     */
    @Override
    public boolean removeById(Serializable id) {
        if(id==null){
            return false;
        }
        //转换为Long类型
        Long appId=Long.valueOf(id.toString());
        if(appId<=0){
            return false;
        }
        //先删除关联的对话历史
        try{
            chatHistoryService.deleteByAppId(appId);
        }catch (Exception e){
            //记录日志但不阻止应用删除
            log.error("删除应用关联对话历史失败:{}",e.getMessage());
        }
        //调用父类方法执行实际删除
        return super.removeById(id);
    }

    @Override
    public Long createApp(AppAddRequest appAddRequest, User loginUser) {
        //参数校验
        String initPrompt=appAddRequest.getInitPrompt();
        ThrowUtils.throwIf(StrUtil.isBlank(initPrompt), ErrorCode.PARAMS_ERROR, "初始化提示不能为空");
        //构造入库对象
        App app=new App();
        BeanUtil.copyProperties(appAddRequest, app);
        app.setUserId(loginUser.getId());
        //应用名称暂时未initprompt前12位
        app.setAppName(initPrompt.substring(0, Math.min(initPrompt.length(), 12)));
        //AI只能选择代码生成类型
        CodeGenTypeEnum selectedCodeGenType=aiCodeGenTypeRoutingService.routeCodeGenType(initPrompt);
        app.setCodeGenType(selectedCodeGenType.getValue());
        //插入数据库
        boolean result=this.save(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "创建应用失败");
        log.info("应用创建成功,ID:{},类型：{}",app.getId(),selectedCodeGenType.getValue());
        return app.getId();
    }

    @Override
    public AppStatisticsVO getAppStatistics() {
        AppStatisticsVO statisticsVO = new AppStatisticsVO();

        // 获取总应用数
        long totalApps = this.count();
        statisticsVO.setTotalApps(totalApps);

        // 获取本周新增应用数
        LocalDateTime weekStart = LocalDateTime.now().minusDays(7).withHour(0).withMinute(0).withSecond(0);
        long weeklyNewApps = this.count(QueryWrapper.create()
                .gt("createTime", weekStart)
                .eq("isDelete", 0));
        statisticsVO.setWeeklyNewApps(weeklyNewApps);

        // 获取今日新增应用数
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        long todayNewApps = this.count(QueryWrapper.create()
                .gt("createTime", todayStart)
                .eq("isDelete", 0));
        statisticsVO.setTodayNewApps(todayNewApps);

        // 获取各类型应用数量
        List<AppStatisticsVO.TypeCount> typeCounts = new ArrayList<>();
        for (CodeGenTypeEnum type : CodeGenTypeEnum.values()) {
            long count = this.count(QueryWrapper.create()
                    .eq("codeGenType", type.getValue())
                    .eq("isDelete", 0));
            if (count > 0) {
                AppStatisticsVO.TypeCount typeCount = new AppStatisticsVO.TypeCount();
                typeCount.setType(type.getValue());
                typeCount.setTypeName(type.getText());
                typeCount.setCount(count);
                typeCounts.add(typeCount);
            }
        }
        statisticsVO.setCodeGenTypeCounts(typeCounts);

        // 获取最近7天每日新增应用趋势
        List<AppStatisticsVO.DailyCount> dailyTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dayStart = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime dayEnd = dayStart.plusDays(1);
            long count = this.count(QueryWrapper.create()
                    .ge("createTime", dayStart)
                    .lt("createTime", dayEnd)
                    .eq("isDelete", 0));
            AppStatisticsVO.DailyCount dailyCount = new AppStatisticsVO.DailyCount();
            dailyCount.setDate(dayStart.toLocalDate().toString());
            dailyCount.setCount(count);
            dailyTrend.add(dailyCount);
        }
        statisticsVO.setDailyAppTrend(dailyTrend);

        return statisticsVO;
    }
}
