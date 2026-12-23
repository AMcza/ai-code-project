package org.example.cmmaicodebacktend.deploy;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 基于Node serve工具部署
 */
@Service
public class ServeDeployService {

    private static final String CODE_BASE_DIR="tmp/code_output";

    private static final int SERVE_PORT=3000;

    private static Process serveProcess;

    /**
     * 启动serve服务
     */
    public void startServeService(){
        try{
            if(serveProcess==null || !serveProcess.isAlive()){
                ProcessBuilder pb;
                if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                    pb = new ProcessBuilder("cmd", "/c", "npx", "serve", CODE_BASE_DIR, "-p", String.valueOf(SERVE_PORT));
                } else {
                    pb = new ProcessBuilder("npx", "serve", CODE_BASE_DIR, "-p", String.valueOf(SERVE_PORT));
                }
                pb.redirectErrorStream(true);
                serveProcess=pb.start();
                System.out.println("应用已经部署端口:"+SERVE_PORT);
            }
        } catch (Exception e) {
            System.err.println("Failed to start serve service: " + e.getMessage());
            e.printStackTrace(); // 或使用日志框架如 log.error("...", e);
            throw new RuntimeException("Fail to start serve service", e); // 保留 cause
        }
    }

    /**
     * 停止serve服务
     */
    public void stopServeService(){
        if(serveProcess!=null && serveProcess.isAlive()){
            serveProcess.destroy();
            try{
                serveProcess.waitFor(5, TimeUnit.SECONDS);
                System.out.println("应用部署服务关闭");
            }catch (InterruptedException e){
                serveProcess.destroyForcibly();
                System.out.println("应用部署服务关闭");
            }
        }
    }
}
