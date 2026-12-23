package org.example.cmmaicodebacktend.deploy;
import jakarta.annotation.PreDestroy;
import org.example.cmmaicodebacktend.deploy.ServeDeployService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ServeLifecycleManager {

    @Autowired
    private ServeDeployService serveDeployService;

    /**
     * SpringBoot 启动完成后启动Serve服务
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady(){
        serveDeployService.startServeService();
    }

    /**
     * SpringBoot 关闭时停止Serve服务
     */
    @PreDestroy
    public void onApplicationShutdown(){
        System.out.println("Shutting down Serve service...");
        serveDeployService.stopServeService();
    }
}
