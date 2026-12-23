package org.example.cmmaicodebacktend.core.saver;

import cn.hutool.core.util.StrUtil;
import org.example.cmmaicodebacktend.ai.model.HtmlCodeResult;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.core.saver.CodeFileSaverTemplate;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;

import java.io.File;

/**
 * HTML 代码文件保存器
 * 功能：仅从结果中提取 HTML 内容并保存为 index.html，忽略其他语言片段（如独立的 CSS/JS）。
 */
public class HtmlCodeFileSaverTemplate extends CodeFileSaverTemplate<HtmlCodeResult> {

    @Override
    protected CodeGenTypeEnum genTypeEnum() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    protected void saveFiles(HtmlCodeResult result, String baseDirPath) {
        // 1. 获取纯 HTML 代码
        String htmlContent = result.getHtmlCode();

        // 2. 双重检查：虽然 validateInput 已检查，但在执行 IO 前再次确保内容有效
        if (StrUtil.isBlank(htmlContent)) {
            // 理论上不会走到这里，因为 validateInput 会先抛出异常，但为了防御性编程保留
            return;
        }

        // 3. 确保基础目录存在 (假设 writeToFile 内部不自动创建父目录，若基类已处理可省略)
        File baseDir = new File(baseDirPath);
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }

        // 4. 仅保存 HTML 文件
        // 文件名固定为 index.html，也可根据需求改为动态命名
        writeToFile(baseDirPath, "index.html", htmlContent);

        // 注意：此处故意不保存 CSS 或 JS 为独立文件。
        // 如果 result 中包含 CSS/JS 且需要内联，应在生成 HtmlCodeResult 之前处理完毕。
    }

    @Override
    protected void validateInput(HtmlCodeResult result) {
        super.validateInput(result);

        // 严格校验：HTML 代码绝不能为空
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML 代码内容不能为空，无法生成文件");
        }

        // 可选：如果业务要求必须包含 <html> 标签，可以在此增加正则校验
        // if (!result.getHtmlCode().contains("<html")) { ... }
    }
}