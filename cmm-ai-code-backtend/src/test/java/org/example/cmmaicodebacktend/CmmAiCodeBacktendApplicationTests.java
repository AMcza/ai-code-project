package org.example.cmmaicodebacktend;

import jakarta.annotation.Resource;
import org.example.cmmaicodebacktend.ai.model.HtmlCodeResult;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.core.AiCodeGeneratorFacade;
import org.example.cmmaicodebacktend.ai.AiCodeGeneratorService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.io.File;
import java.util.List;

@SpringBootTest
class CmmAiCodeBacktendApplicationTests {

    @Test
    void contextLoads() {

    }

    @Resource
    private AiCodeGeneratorService aiCodeGeneratorService;

    @Test
    void generateHtmlCode(){
        String result= aiCodeGeneratorService.generateCode("做一个程序员cmm的工作记录小工具");
        Assertions.assertNotNull(result);
    }

    @Test
    void generateMultiFileCode(){
        HtmlCodeResult multiFileCode= aiCodeGeneratorService.generateHtmlCode("做个程序员cmm的留言板");
        Assertions.assertNotNull(multiFileCode);
    }
    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void generateAndSaveCode(){
        Flux<String> codeStream=aiCodeGeneratorFacade.generateAndSaveCodeStream("生成一个登录页面,总共不超过20行泰马", CodeGenTypeEnum.HTML,1L);
        //阻塞等待所有数据收集完成
        List<String> result=codeStream.collectList().block();
        //验证结果
        Assertions.assertNotNull(result);
        //拼接字符串
        String completeContent=String.join("",result);
        Assertions.assertNotNull(completeContent);
    }

    @Test
    void generateAndSaveCodeStream() {
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream("任务记录网站", CodeGenTypeEnum.MULTI_FILE,1L);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
        // 验证结果
        Assertions.assertNotNull(result);
        String completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }

    @Test
    void generateAndSaveCode2() {
        File file = aiCodeGeneratorFacade.generateAndSaveCode("任务记录网站", CodeGenTypeEnum.MULTI_FILE, 1L);
        Assertions.assertNotNull(file);
    }

    @Test
    void generateAndSaveCodeStream2() {
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream("任务记录网站", CodeGenTypeEnum.MULTI_FILE, 1L);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
        // 验证结果
        Assertions.assertNotNull(result);
        String completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }

    @Test
    void test2(){
        File file=aiCodeGeneratorFacade.generateAndSaveCode("任务记录网站",CodeGenTypeEnum.MULTI_FILE,1L);
        Assertions.assertNotNull(file);
    }
}
