package com.mjoys.smart.core.vo;

import lombok.Data;

@Data
public class ModelVO {
    /**
     *  主键id
     */
    private Integer id;
    /**
     *  模型编码
     */
    private String modelCode;
    /**
     *  模型名称
     */
    private String modelName;
    /**
     *  模型描述
     */
    private String modelDesc;
    /**
     *  模型类型
     */
    private Integer modelType;
    /**
     *  模型API密钥
     */
    private String apiKey;
}
