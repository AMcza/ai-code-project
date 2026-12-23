package org.example.cmmaicodebacktend;

import org.example.cmmaicodebacktend.utils.WebScreenshotUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;

/**
 * 网页截图工具测试类
 * 注意: 需要 Chrome 浏览器和 ChromeDriver 支持。
 * 如果 ChromeDriver 下载失败,检查网络是否可以访问 ChromeDriver 下载源,
 * 或在 WebScreenshotUtils 中配置国内镜像源。
 */
public class ScreenshotTest {

    @BeforeAll
    static void setUp() {
        // 确保 ChromeDriver WebDriver 可以在首次调用时延迟初始化
        System.out.println("ScreenshotTest 开始运行,WebDriver 将在首次截图时延迟初始化");
    }

    @AfterAll
    static void tearDown() {
        // 清理 WebDriver 资源
        WebScreenshotUtils.quitWebDriver();
        System.out.println("ScreenshotTest 结束,WebDriver 已释放");
    }

    @Test
    void saveWebPageScreenshot() {
        String testUrl = "https://www.baidu.com";
        String webPageScreenshot = WebScreenshotUtils.saveWebPageScreenshot(testUrl);
        Assertions.assertNotNull(webPageScreenshot, "截图结果不能为空");

        // 验证截图文件存在
        File screenshotFile = new File(webPageScreenshot);
        Assertions.assertTrue(screenshotFile.exists(), "截图文件应该存在");
        Assertions.assertTrue(screenshotFile.length() > 0, "截图文件大小应大于0");

        // 清理测试生成的截图文件
        File parentDir = screenshotFile.getParentFile();
        if (parentDir != null && parentDir.exists()) {
            deleteDirectory(parentDir);
            System.out.println("已清理测试截图目录: " + parentDir.getAbsolutePath());
        }
    }

    @Test
    void saveWebPageScreenshotWithBlankUrl() {
        // 空URL应该返回 null
        String result = WebScreenshotUtils.saveWebPageScreenshot("");
        Assertions.assertNull(result, "空URL应该返回null");
    }

    @Test
    void saveWebPageScreenshotWithNullUrl() {
        // null URL 应该返回 null
        String result = WebScreenshotUtils.saveWebPageScreenshot(null);
        Assertions.assertNull(result, "null URL应该返回null");
    }

    private static void deleteDirectory(File directory) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        directory.delete();
    }
}
