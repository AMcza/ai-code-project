package org.example.cmmaicodebacktend.ai;
//Ai只能选择服务

import dev.langchain4j.service.SystemMessage;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;

public interface AiCodeGenTypeRoutingService {

    /**
     * 根据用户需求只能选择代码类型
     * @param userPrompt
     * @return
     */
    @SystemMessage(fromResource="prompt/codegen-routing-system-prompt.txt")
    CodeGenTypeEnum routeCodeGenType(String userPrompt);
    
}
