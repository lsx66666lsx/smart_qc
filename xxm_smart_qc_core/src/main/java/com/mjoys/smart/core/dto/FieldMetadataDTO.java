package com.mjoys.smart.core.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 字段表
 * @TableName t_qc_field_metadata
 */
@Data
@Accessors(chain = true)
public class FieldMetadataDTO {
    /**
     * 字段ID
     */
    private Integer id;

    /**
     * 质检对象
     */
    private Integer qcObject;

    /**
     * 字段英文标识 (如 scene_id)
     */
    private String fieldCode;

    /**
     * 字段中文名称 (如 场景编号)
     */
    private String fieldLabelCn;

    /**
     * 字段数据类型(STRING, NUMBER, DATE)
     */
    private Integer fieldType;

    /**
     * 是否允许操作 0-不允许 1-允许
     */
    private Integer isOperable;

    /**
     * 允许的操作符 (逗号分隔，如 equals,not_equals,equals,greater_than,less_than,not_contains,contains)
     */
    private String allowedOperators;

    /**
     * 字段描述
     */
    private String description;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}