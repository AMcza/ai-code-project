package org.example.cmmaicodebacktend.langgraph4j.state;

import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;

@Getter
public enum ImageCategoryEnum {
    CONTENT("内容图片","CONTENT"),
    LOGO("LOGO图片","LOGO"),
    ILLUSTRATION("插画图片","ILLUSTRATION"),
    ARCHITECHTURE("架构图片","ARCHITECHTURE"),
    ;

    private final String text;

    private final String value;

    ImageCategoryEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 根据value获取枚举
     * @param value
     * @return
     */
    public static ImageCategoryEnum getEnumByValue(String value){
        if(ObjectUtils.isEmpty(value)){
            return null;
        }
        for(ImageCategoryEnum imageCategoryEnum:ImageCategoryEnum.values()) {
            if (imageCategoryEnum.getValue().equals(value)) {
                return imageCategoryEnum;
            }
        }
        return null;
    }
}
