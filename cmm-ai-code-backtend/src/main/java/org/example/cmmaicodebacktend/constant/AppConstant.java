package org.example.cmmaicodebacktend.constant;

public interface AppConstant {

    /**
     * 精选应用的优先级
     */
    Integer GOOD_APP_PRIORITY = 99;

    /**
     * 默认应用优先级
     */
    Integer DEFAULT_APP_PRIORITY = 0;

    /**
     * 应用生成目录
     */
    String CODE_OUTPUT_ROOT_DIR=System.getProperty("user.dir")+"/tmp/code_output";

    /**
     * 应用部署目录
     */
    String CODE_DEPLOY_ROOT_DIR=System.getProperty("user.dir")+"/tmp/code_deploy";

    /**
     * 应用部署域名（对外提供访问）
     */
    String CODE_DEPLOY_HOST="http://localhost";

    /**
     * 应用部署内部访问域名（用于截图等内部服务）
     * 包含端口号和 context-path，因为 Selenium ChromeDriver 直接访问 Spring Boot 服务
     */
    String CODE_DEPLOY_INTERNAL_HOST="http://localhost:8123/api/static";
}

