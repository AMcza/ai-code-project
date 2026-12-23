package org.example.cmmaicodebacktend.utils;


import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.net.URL;
import java.time.Duration;
import java.util.UUID;

@Slf4j
public class WebScreenshotUtils {

    private static volatile WebDriver webDriver;
    private static final Object DRIVER_LOCK = new Object();

    /**
     * 初始化Chrome浏览器驱动(延迟初始化,线程安全)
     * @param width
     * @param height
     * @return
     */
    private static WebDriver initChromeDriver(int width,int height){
        try{
            //自动管理ChromeDriver,优先使用国内镜像源
            WebDriverManager wdm = WebDriverManager.chromedriver();
            //国内环境使用npm镜像加速ChromeDriver下载
            try {
                wdm.driverRepositoryUrl(new URL("https://registry.npmmirror.com/-/binary/chrome-for-testing"));
            } catch (Exception mirrorEx) {
                log.warn("配置ChromeDriver镜像源失败,使用默认源", mirrorEx);
            }
            wdm.setup();
            //配置Chrome选项
            ChromeOptions options=new ChromeOptions();
            //无头模式
            options.addArguments("--headless=new");
            //禁用GPU
            options.addArguments("--disable-gpu");
            //禁用沙盒模式
            options.addArguments("--no-sandbox");
            //禁用开发者shm使用
            options.addArguments("--disable-dev-shm-usage");
            //设置窗口大小
            options.addArguments("--window-size="+width+","+height);
            //禁用扩展
            options.addArguments("--disable-extensions");
            //设置用户代理
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            //创建驱动
            WebDriver driver=new ChromeDriver(options);
            //设置页面加载超时
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            //设置隐式等待
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

            return driver;
        }catch (Exception e){
            log.error("初始化Chrome浏览器失败",e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"初始化Chrome浏览器失败");
        }
    }

    /**
     * 获取WebDriver实例(延迟初始化,双重检查锁定)
     */
    private static WebDriver getWebDriver(){
        if(webDriver==null){
            synchronized (DRIVER_LOCK){
                if(webDriver==null){
                    final int DEFAULT_WIDTH=1600;
                    final int DEFAULT_HEIGHT=900;
                    webDriver=initChromeDriver(DEFAULT_WIDTH,DEFAULT_HEIGHT);
                }
            }
        }
        return webDriver;
    }

    /**
     * 关闭WebDriver并释放资源
     */
    public static void quitWebDriver(){
        synchronized (DRIVER_LOCK){
            if(webDriver!=null){
                try{
                    webDriver.quit();
                }catch (Exception e){
                    log.error("关闭WebDriver失败",e);
                }finally {
                    webDriver=null;
                }
            }
        }
    }

    /**
     * 保存图片到文件
     * @param imageBytes
     * @param imagePath
     */
    private static void saveImage(byte[] imageBytes,String imagePath){
        try{
            FileUtil.writeBytes(imageBytes,imagePath);
        }catch (Exception e){
            log.error("保存图片失败:{}",imagePath,e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"保存图片失败");
        }
    }

    /**
     * 压缩图片
     * @param originalImagePath
     * @param compressedImagePath
     */
    private static void compressImage(String originalImagePath,String compressedImagePath){
        //压缩图片质量(0.1=10%质量)
        final float COMPRESSION_QUALITY=0.3f;
        try{
            ImgUtil.compress(
                    FileUtil.file(originalImagePath),
                    FileUtil.file(compressedImagePath),
                    COMPRESSION_QUALITY
            );
        }catch (Exception e){
            log.error("压缩图片失败:{}->{}",originalImagePath,compressedImagePath);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"压缩图片失败");
        }
    }

    /**
     * 等待页面加载完成
     * @param driver
     */
    private static void waitForPageLoad(WebDriver driver){
        try{
            //创建等待页面加载对象
            WebDriverWait wait=new WebDriverWait(driver,Duration.ofSeconds(10));
            //等待document.readyState为complete
            wait.until(webDriver->
                    ((JavascriptExecutor) webDriver)
                            .executeScript("return document.readyState")
                            .equals("complete")
            );
            //额外等待一段时间,确保动态内容加载完成
            Thread.sleep(2000);
            log.info("页面加载完成");
        } catch (Exception e) {
            log.error("等待页面加载时出现异常,继续执行截图",e);
        }
    }

    public static String saveWebPageScreenshot(String webUrl){
        if(StrUtil.isBlank(webUrl)){
            log.error("网页URL不能为空");
            return null;
        }
        try{
            //创建临时目录
            String rootPath=System.getProperty("user.dir")+ File.separator+"tmp"+File.separator+"screenshots"
                    +File.separator+ UUID.randomUUID().toString().substring(0,8);
            FileUtil.mkdir(rootPath);
            //图片后缀
            final String IMAGE_SUFFIX=".png";
            //原始截图文件路径
            String imageSavePath=rootPath+File.separator+ RandomUtil.randomNumbers(5)+IMAGE_SUFFIX;
            //获取WebDriver实例(延迟初始化)
            WebDriver driver=getWebDriver();
            //访问网页
            driver.get(webUrl);
            //等待页面加载完成
            waitForPageLoad(driver);
            //截图
            byte[] screenshotBytes=((TakesScreenshot)driver).getScreenshotAs(OutputType.BYTES);
            //保存截图
            saveImage(screenshotBytes,imageSavePath);
            log.info("原始截图保存成功：{}",imageSavePath);
            //压缩图片
            final String COMPRESSION_SUFFIX="_compressed.jpg";
            String compressedImagePath=rootPath+File.separator+ RandomUtil.randomNumbers(5)+COMPRESSION_SUFFIX;
            compressImage(imageSavePath,compressedImagePath);
            log.info("压缩截图保存成功：{}",compressedImagePath);
            //删除原图片
            FileUtil.del(imageSavePath);
            return compressedImagePath;
        }catch (Exception e){
            log.error("网页截图失败:{}",webUrl,e);
            return null;
        }
    }
}
