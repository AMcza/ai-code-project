package org.example.cmmaicodebacktend;

import jakarta.annotation.Resource;
import org.example.cmmaicodebacktend.ai.model.HtmlCodeResult;
import org.example.cmmaicodebacktend.ai.model.MultiFileCodeResult;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.core.AiCodeGeneratorFacade;
import org.example.cmmaicodebacktend.core.CodeParser;
import org.example.cmmaicodebacktend.ai.AiCodeGeneratorService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class CodeParserTest {
    @Resource
    private AiCodeGeneratorService aiCodeGeneratorService;

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void parseHtmlCode() {
        String codeContent = """
                随便写一段描述：
                html 格式
                <!DOCTYPE html>
                <html>
                <head>
                    <title>测试页面</title>
                </head>
                <body>
                    <h1>Hello World!</h1>
                </body>
                </html>

                随便写一段描述
                """;
        HtmlCodeResult result = CodeParser.parseHtmlCode(codeContent);
        assertNotNull(result);
        assertNotNull(result.getHtmlCode());
    }

    @Test
    void generteVueProjectCode() {
        // 使用时间戳作为 appId，避免历史对话记忆的影响
        long appId = System.currentTimeMillis();
        Flux<String> codeStream=aiCodeGeneratorFacade.generateAndSaveCodeStream(
                "创建一个完整的 Vue3 任务记录网站项目，要求代码不超过200行",
                CodeGenTypeEnum.VUE_PROJECT,appId
        );
        List<String> codeList=codeStream.collectList().block();
        assertNotNull(codeList);
        Assertions.assertNotNull(codeList);
    }

}

