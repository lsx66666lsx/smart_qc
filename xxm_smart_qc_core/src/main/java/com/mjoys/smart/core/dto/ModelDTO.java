package com.mjoys.smart.core.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.esotericsoftware.kryo.serializers.FieldSerializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NonNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class ModelDTO {
    /**
     * 主键ID
     */
    private Integer id;
    /**
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空")
    @Size(max = 10, message = "模型名称长度不能超过10")
    private String modelName;
    /**
     * 模型描述
     */
    @NotBlank(message = "模型描述不能为空")
    @Size(max = 500, message = "模型描述长度不能超过500")
    private String modelDesc;
    /**
     * 模型类型
     */
    @NotNull(message = "模型类型不能为空")
    //只能为0，1
    @Min(value = 0, message = "模型类型只能为0或1")
    @Max(value = 1, message = "模型类型只能为0或1")
    private Integer modelType;
    /**
     * 模型API密钥
     */
    private String apiKey;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
