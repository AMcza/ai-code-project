package org.example.cmmaicodebacktend.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.constant.AppConstant;
import org.example.cmmaicodebacktend.service.AppService;
import org.example.cmmaicodebacktend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;

/**
 * 静态资源获取接口
 */
@RestController
@RequestMapping("/static")
@Slf4j
public class StaticResourceController {

    @Autowired
    private UserService userService;

    @Autowired
    private AppService appService;

    /**
     * 提供静态资源访问，支持目录重定向
     * 访问格式：http://localhost:8123/api/static/{deployKey}[/{fileName}]
     * 支持两种访问方式：
     * 1. 使用 deployKey（如 abc123）从部署目录读取
     * 2. 使用 codeGenType_appId（如 vue_project_123）从代码输出目录读取
     * @param deployKey
     * @param request
     * @return
     */
    @GetMapping("/{deployKey}/**")
    public ResponseEntity<Resource> serveStaticResource(@PathVariable String deployKey, HttpServletRequest request){
        try{
            String contextPath = request.getContextPath();
            String pathWithinApp = request.getRequestURI().substring(contextPath.length());
            String prefix = "/static/" + deployKey;
            if (!pathWithinApp.startsWith(prefix)) {
                log.warn("请求路径不匹配前缀: pathWithinApp={}, prefix={}", pathWithinApp, prefix);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            String resourcePath = pathWithinApp.substring(prefix.length());
            //如果是目录访问(不带斜杠),重定向到带斜杠的URL
            if (resourcePath.isEmpty()) {
                HttpHeaders headers = new HttpHeaders();
                headers.add("Location", request.getRequestURI() + "/");
                return new ResponseEntity<>(headers, HttpStatus.MOVED_PERMANENTLY);
            }
            //默认返回index.html
            if (resourcePath.equals("/")) {
                resourcePath = "/index.html";
            }
            
            //构建文件路径 - 尝试多个可能的路径
            String[] possiblePaths = buildPossibleFilePaths(deployKey, resourcePath);
            
            for (String filePath : possiblePaths) {
                File file = new File(filePath);
                if (file.exists() && file.isFile()) {
                    log.debug("找到静态资源文件: {}", filePath);
                    Resource resource = new FileSystemResource(file);
                    return ResponseEntity.ok()
                            .header("Content-Type", getContentTypeWithCharset(filePath))
                            .body(resource);
                }
            }
            
            log.warn("静态资源文件不存在，尝试的路径: {}, deployKey={}, resourcePath={}", 
                    possiblePaths, deployKey, resourcePath);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }catch (Exception e){
            log.error("提供静态资源时发生异常: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 构建可能的文件路径列表
     * 支持两种访问方式：
     * 1. 使用 deployKey（如 abc123）从部署目录读取
     * 2. 使用 codeGenType_appId（如 vue_project_123）从代码输出目录读取
     */
    private String[] buildPossibleFilePaths(String deployKey, String resourcePath) {
        String normalizedPath = resourcePath.replace("/", File.separator);
        
        // 1. 尝试从部署目录读取（deployKey 格式，如 abc123）
        String deployDirectPath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey + normalizedPath;
        String deployDistPath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey + File.separator + "dist" + normalizedPath;
        
        // 2. 尝试从代码输出目录读取（codeGenType_appId 格式，如 vue_project_123）
        String outputDirectPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + deployKey + normalizedPath;
        String outputDistPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + deployKey + File.separator + "dist" + normalizedPath;
        
        return new String[]{deployDirectPath, deployDistPath, outputDirectPath, outputDistPath};
    }

    /**
     * 根据文件扩展名返回字符编码的Content-Type
     * @param filePath
     * @return
     */
    private String getContentTypeWithCharset(String filePath){
        if(filePath.endsWith(".html")) return "text/html;charset=UTF-8";
        if(filePath.endsWith(".css")) return "text/css;charset=UTF-8";
        if(filePath.endsWith(".js")) return "application/javascript;charset=UTF-8";
        if(filePath.endsWith(".png")) return "image/png";
        if(filePath.endsWith(".jpg") || filePath.endsWith(".jpeg")) return "image/jpeg";
        if(filePath.endsWith(".svg")) return "image/svg+xml";
        if(filePath.endsWith(".json")) return "application/json;charset=UTF-8";
        return "application/octet-stream";
    }

}
