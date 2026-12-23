package org.example.cmmaicodebacktend.core.saver;

import org.example.cmmaicodebacktend.ai.model.HtmlCodeResult;
import org.example.cmmaicodebacktend.ai.model.MultiFileCodeResult;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;

import java.io.File;

/**
 * 代码文件保存执行器
 * 根据代码生成类型执行相应的保存逻辑
 */
public class CodeFileSaverExecutor {

    private static final HtmlCodeFileSaverTemplate htmlCodeFileSaverTemplate = new HtmlCodeFileSaverTemplate();
    private static final MultiFileCodeFileSaverTemplate multiFileCodeSaverTemplate = new MultiFileCodeFileSaverTemplate();

    /**
     * 执行代码保存(使用appId)
     * @param codeResult
     * @param codeGenTypeEnum
     * @param appId
     * @return
     */
    public static File executeSaver(Object codeResult, CodeGenTypeEnum codeGenTypeEnum,Long appId){
        return switch (codeGenTypeEnum){
            case HTML -> htmlCodeFileSaverTemplate.saveCode((HtmlCodeResult) codeResult,appId);
            case MULTI_FILE -> multiFileCodeSaverTemplate.saveCode((MultiFileCodeResult) codeResult,appId);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR,"不支持的代码生成类型:"+codeGenTypeEnum);
        };
    }
}
