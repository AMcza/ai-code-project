package org.example.cmmaicodebacktend.model.dto.app;

import lombok.Data;

import java.io.Serializable;
@Data
public class AppAddRequest implements Serializable {

    /**
     * 应用初始化的prompt
     */
    private String initPrompt;

    /**
     * 代码生成类型（枚举）
     */
    private String codeGenType;

    private static final long serialVersionUID = 1L;
}
