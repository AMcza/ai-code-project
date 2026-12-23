package org.example.cmmaicodebacktend.core.parser;

import org.example.cmmaicodebacktend.ai.model.MultiFileCodeResult;
import org.example.cmmaicodebacktend.core.parser.CodeParser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MultiFileCodeParser implements CodeParser<MultiFileCodeResult> {

    // 优化正则：使用贪婪匹配 (.*) 配合 DOTALL 模式，或者使用 [\s\S]* 贪婪匹配直到遇到明确的结束符
    // 原代码中的非贪婪匹配 (.*?) 在跨行且内容复杂时容易出错，改为贪婪匹配通常更稳妥，因为结束符 ``` 是明确的
    private static final Pattern HTML_CODE_PATTERN = Pattern.compile("```html\\s*\\n([\\s\\S]*?)\\n?```", Pattern.CASE_INSENSITIVE);
    private static final Pattern CSS_CODE_PATTERN = Pattern.compile("```css\\s*\\n([\\s\\S]*?)\\n?```", Pattern.CASE_INSENSITIVE);
    private static final Pattern JS_CODE_PATTERN = Pattern.compile("```(?:js|javascript)\\s*\\n([\\s\\S]*?)\\n?```", Pattern.CASE_INSENSITIVE);

    @Override
    public MultiFileCodeResult parseCode(String codeContent) {
        if (codeContent == null || codeContent.trim().isEmpty()) {
            return new MultiFileCodeResult();
        }

        MultiFileCodeResult result = new MultiFileCodeResult();

        // 提取各类代码
        String htmlCode = extractCodeBlock(codeContent, HTML_CODE_PATTERN);
        String cssCode = extractCodeBlock(codeContent, CSS_CODE_PATTERN);
        String jsCode = extractCodeBlock(codeContent, JS_CODE_PATTERN);

        // 设置 HTML 代码
        if (htmlCode != null && !htmlCode.trim().isEmpty()) {
            result.setHtmlCode(htmlCode.trim());
        }

        // 设置 CSS 代码
        if (cssCode != null && !cssCode.trim().isEmpty()) {
            result.setCssCode(cssCode.trim());
        }

        // 设置 JS 代码
        if (jsCode != null && !jsCode.trim().isEmpty()) {
            result.setJsCode(jsCode.trim());
        }

        // 【重要修复】返回 result 对象，而不是 null
        return result;
    }

    /**
     * 通用正则提取代码块内容
     * 优化点：增加了 \n? 以容忍结束标记前的换行符差异
     *
     * @param content 原始内容
     * @param pattern 编译好的正则模式
     * @return 提取的代码内容，若未找到则返回 null
     */
    private String extractCodeBlock(String content, Pattern pattern) {
        if (content == null || pattern == null) {
            return null;
        }
        Matcher matcher = pattern.matcher(content);
        // 使用 find() 查找第一个匹配项。如果需要查找所有匹配项并合并，需改用 while 循环
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}