package org.example.cmmaicodebacktend.ai.tools;

import cn.hutool.json.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FileDeleteTool extends BaseTool{


    @Override
    public String getToolName() {
        return "deleteFile";
    }

    @Override
    public String getDisplayName() {
        return "删除文件";
    }

    @Override
    public String generateToolExecutedResult(JSONObject arguments) {
        String relativeFilePath=arguments.getStr("relativeFilePath");
        return String.format("[工具调用] %s %s",getDisplayName(),relativeFilePath);
    }
}
