package org.example.cmmaicodebacktend.core.parser;

import org.example.cmmaicodebacktend.ai.model.HtmlCodeResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * html策略解析器
 */
public class HtmlCodeParser implements CodeParser<HtmlCodeResult>{

    private static final Pattern HTML_CODE_PATTERN = Pattern.compile("```html\\s*\\n([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);

    @Override
    public HtmlCodeResult parseCode(String codeContent) {
        HtmlCodeResult result=new HtmlCodeResult();
        //提取Html代码
        String htmlCode=extractHtmlCode(codeContent);
        if(htmlCode!=null && !htmlCode.trim().isEmpty()){
            result.setHtmlCode(htmlCode.trim());
        }else {
            //如果没有找到代码块，将整个内容作为HTML
            result.setHtmlCode(codeContent.trim());
        }
        return result;
    }

    /**
     * 正则提取html内容
     * @param content
     * @return
     */
    private String extractHtmlCode(String content){
        Matcher matcher=HTML_CODE_PATTERN.matcher(content);
        if(matcher.find()){
            return matcher.group(1);
        }
        return null;
    }
}
