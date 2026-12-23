package org.example.cmmaicodebacktend.ai.tools.oldtools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import lombok.extern.slf4j.Slf4j;
import org.example.cmmaicodebacktend.constant.AppConstant;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件删除工具。
 */
@Slf4j
public class FileDeleteTool {

    @Tool("删除指定路径的文件")
    public String deleteFile(
            @P("文件的相对路径") String relativeFilePath,
            @ToolMemoryId Long appId
    ){
        try{
            Path path= Paths.get(relativeFilePath);
            if(!path.isAbsolute()){
                String projectDirName="vue_project_"+appId;
                Path projectRoot=Paths.get(AppConstant.CODE_OUTPUT_ROOT_DIR,projectDirName);
                path=projectRoot.resolve(relativeFilePath);
            }
            if(!Files.exists(path)){
                return "警告：文件不存在,无需删除-"+relativeFilePath;
            }
            if(!Files.isRegularFile(path)){
                return "警告：不是常规文件,无需删除-"+relativeFilePath;
            }
            //安全检查：避免删除重要文件
            String fileName=path.getFileName().toString();
            if(isImportantFile(fileName)){
                return "错误：不允许删除重要文件-"+fileName;
            }
            Files.delete(path);
            log.info("删除文件成功:"+relativeFilePath);
            return "删除文件成功:"+relativeFilePath;
        }catch (IOException e){
            String errorMessage="删除文件失败:"+relativeFilePath+",错误："+e.getMessage();
            log.error(errorMessage,e);
            return errorMessage;
        }
    }

    private boolean isImportantFile(String fileName){
        String[] importantFiles={
                "package.json","package-lock.json","yarn.lock","pnpm-lock.yaml",
                "vite.config.js","vite.config.ts","vue.config.js","tsconfig.json",
                "tsconfig.app.json","tsconfig.node.js","index.html","main.js","main.ts",
                "App.vue",".gitignore","README.md",".env",".env.development",".env.production",
        };
        for(String importantFile:importantFiles){
            if(fileName.equals(importantFile)){
                return true;
            }
        }
        return false;
    }
}
