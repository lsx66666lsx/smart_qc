package com.mjoys.smart.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 字段表
 * @TableName t_qc_field_metadata
 */
@Data
@Accessors(chain = true)
@TableName(value ="t_qc_field_metadata")
public class FieldMetadataEntity {
    /**
     * 字段ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 质检对象
     */
    @TableField(value = "qc_object")
    private Integer qcObject;

    /**
     * 字段英文标识 (如 scene_id)
     */
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 字段中文名称 (如 场景编号)
     */
    @TableField(value = "field_label_cn")
    private String fieldLabelCn;

    /**
     * 字段数据类型(STRING, NUMBER, DATE)
     */
    @TableField(value = "field_type")
    private Integer fieldType;

    /**
     * 是否允许操作 0-不允许 1-允许
     */
    @TableField(value = "is_operable")
    private Integer isOperable;

    /**
     * 允许的操作符 (逗号分隔，如 equals,not_equals,equals,greater_than,less_than,not_contains,contains)
     */
    @TableField(value = "allowed_operators")
    private String allowedOperators;

    /**
     * 字段描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}