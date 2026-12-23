package org.example.cmmaicodebacktend.core.saver;

import cn.hutool.core.util.StrUtil;
import org.example.cmmaicodebacktend.ai.model.MultiFileCodeResult;
import org.example.cmmaicodebacktend.ai.model.enums.CodeGenTypeEnum;
import org.example.cmmaicodebacktend.exception.BusinessException;
import org.example.cmmaicodebacktend.exception.ErrorCode;

public class MultiFileCodeFileSaverTemplate extends CodeFileSaverTemplate<MultiFileCodeResult>{

    @Override
    protected CodeGenTypeEnum genTypeEnum() {
        return CodeGenTypeEnum.MULTI_FILE;
    }

    @Override
    protected void saveFiles(MultiFileCodeResult result,String baseDirPath){
        //保存HTML文件
        writeToFile(baseDirPath,"index.html",result.getHtmlCode());
        //保存CSS文件
        writeToFile(baseDirPath,"index.css",result.getCssCode());
        //保存JS文件
        writeToFile(baseDirPath,"index.js",result.getJsCode());
    }

    @Override
    protected void validateInput(MultiFileCodeResult result) {
        super.validateInput(result);
        //至少要有HTML代码,CSS代码和JS代码
        if(StrUtil.isBlank(result.getHtmlCode())){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"HTML代码不能为空");
        }
    }
}
