package org.example.cmmaicodebacktend.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.exception.ErrorCode;
import org.example.cmmaicodebacktend.exception.ThrowUtils;
import org.example.cmmaicodebacktend.manage.CosManager;
import org.example.cmmaicodebacktend.service.ScreenshotService;
import org.example.cmmaicodebacktend.utils.WebScreenshotUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@Slf4j
public class ScreenshotServiceImpl implements ScreenshotService {

    @Resource
    private CosManager cosManager;

    @Override
    public String genenrateAndUploadScreenshot(String webUrl) {
        ThrowUtils.throwIf(StrUtil.isBlank(webUrl), ErrorCode.PARAMS_ERROR,"网页URL不能为空");
        log.info("开始生成网页截图,URL:{}",webUrl);
        //开始生成本地截图
        String localScreenshotPath= WebScreenshotUtils.saveWebPageScreenshot(webUrl);
        ThrowUtils.throwIf(StrUtil.isBlank(localScreenshotPath), ErrorCode.SYSTEM_ERROR,"生成网页截图失败");
        try{
            //2.上传到对象存储
            String cosUrl=uploadScreenshotToCos(localScreenshotPath);
            ThrowUtils.throwIf(StrUtil.isBlank(cosUrl), ErrorCode.SYSTEM_ERROR,"上传截图到对象存储失败");
            log.info("网页截图生成并上传成功:{}->{}",webUrl,cosUrl);
            return cosUrl;
        }finally {
            //3.清理本地文件
            cleanupLocalFile(localScreenshotPath);
        }
    }

    private String uploadScreenshotToCos(String localScreenshotPath){
        if(StrUtil.isBlank(localScreenshotPath)){
            return null;
        }
        File screenshotFile=new File(localScreenshotPath);
        if(!screenshotFile.exists()){
            log.error("截图文件不存在：{}",localScreenshotPath);
            return null;
        }

        //生成cos对象键
        String fileName= UUID.randomUUID().toString().substring(0,8)+"_compressed.jpg";
        String cosKey=generateScreenshotKey(fileName);
        return cosManager.uploadFile(cosKey,screenshotFile);
    }

    /**
     * 生成截图的对象存储键
     * @param fileName
     * @return
     */
    private String generateScreenshotKey(String fileName){
        String datePath= LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return String.format("/screenshots/%s/%s",datePath,fileName);
    }

    /**
     * 清理本地文件
     * @param localFilePath
     */
    private void cleanupLocalFile(String localFilePath){
        File localFile=new File(localFilePath);
        if(!localFile.exists()){
            File parentDir=localFile.getParentFile();
            FileUtil.del(parentDir);
            log.info("本地截图文件已经清理：{}",localFilePath);
        }
    }
}
