package org.example.cmmaicodebacktend.ai.tools;

import cn.hutool.json.JSONObject;
import netscape.javascript.JSObject;

public  abstract class BaseTool {

    /**
     * 获取工具的英文名称
     * @return 工具英文名称
     */
    public abstract String getToolName();

    /**
     * 生成工具请求时的返回值
     * @return 工具中文名称
     */
    public abstract String getDisplayName();

    /**
     * 生成工具请求时的返回值
     * @return
     */
    public String generateToolRequestResponse(){
        return String.format("\n\n[选择工具] %s\n\n",getDisplayName());
    }

    /**
     * 生成工具执行结果格式(保存到数据库)
     * @param arguments 工具执行参数
     * @return 格式化的工具执行结果
     */
    public abstract String generateToolExecutedResult(JSONObject arguments);
}
