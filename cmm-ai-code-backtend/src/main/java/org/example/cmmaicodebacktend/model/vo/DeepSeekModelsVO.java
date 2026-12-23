package org.example.cmmaicodebacktend.model.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * DeepSeek 模型列表 VO
 */
@Data
public class DeepSeekModelsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 对象类型
     */
    private String object;

    /**
     * 模型列表
     */
    private List<ModelInfo> data;

    /**
     * 模型信息
     */
    @Data
    public static class ModelInfo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 模型标识符
         */
        private String id;

        /**
         * 对象类型
         */
        private String object;

        /**
         * 拥有该模型的组织
         */
        private String ownedBy;
    }
}
