package com.mjoys.smart.entity;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 通话记录实体类
 */
@Data
@Accessors(chain = true)
public class CallRecord {
    /**
     * 通话内容
     */
    private String callContent;

    /**
     * 通话时间（时间戳，毫秒级）
     */
    private Long callTime;

    /**
     * 创建时间
     */
    private String createTime; // 若需日期类型可改为LocalDateTime，需配合格式化注解

    /**
     * 流程节点序号
     */
    private String flowNodeSeq;

    /**
     * 是否挂断
     */
    private Boolean hangup;

    /**
     * 是否为主节点
     */
    private Boolean main;

    /**
     * 匹配耗时（毫秒）
     */
    private Integer matchCostTime;

    /**
     * 是否需要学习
     */
    private Boolean needStudy;

    /**
     * 节点ID
     */
    private String nodeId;

    /**
     * 回放唯一标识
     */
    private String playbackUid;

    /**
     * 是否为机器人
     */
    private Boolean robot;

    /**
     * 是否跳过统计
     */
    private Boolean skipStat;

    /**
     * 提示信息
     */
    private String tips;

    /**
     * 语音耗时（毫秒）
     */
    private Integer voiceCostTime;


    /**
     * 触发质检项
     */
    private String ruleCode;

    /**
     * 质检备注
     */
    private String comment;
}