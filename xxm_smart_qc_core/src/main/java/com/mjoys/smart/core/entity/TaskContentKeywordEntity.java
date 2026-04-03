package com.mjoys.smart.core.entity;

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
 * 文本触发关键词表实体。
 *
 * <p>一条记录表示：某个任务详情中的某一句话，命中了某一条规则。</p>
 * <p>如果同一句话同时命中多条规则，就会有多条记录。</p>
 * <p>如果同一个规则下命中了多个关键词，则这些关键词会汇总到 ruleKeywords 中，
 * 命中位置会保存到 keywordRanges 中。</p>
 */
@Data
@Accessors(chain = true)
@TableName(value = "t_qc_task_content_keyword")
public class TaskContentKeywordEntity {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 质检任务id。
     */
    @TableField(value = "task_id")
    private Integer taskId;

    /**
     * 质检任务详情id。
     */
    @TableField(value = "task_detail_id")
    private Long taskDetailId;

    /**
     * 质检模型id，用于标识当前匹配使用的是哪套规则。
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 当前句子触发的规则编号。
     */
    @TableField(value = "rule_code")
    private String ruleCode;

    /**
     * 当前句子在原始对话列表中的下标，从0开始。
     *
     * <p>保留这个字段是为了后续前端按句子高亮时能准确回挂，
     * 避免仅依赖文本内容匹配时出现重复文本歧义。</p>
     */
    @TableField(value = "sentence_index")
    private Integer sentenceIndex;

    /**
     * 触发关键词的原始对话文本。
     */
    @TableField(value = "keyword_text")
    private String keywordText;

    /**
     * 当前规则在这句话里命中的关键词集合，多个关键词用逗号拼接。
     */
    @TableField(value = "rule_keywords")
    private String ruleKeywords;

    /**
     * 当前规则命中的关键词位置区间，JSON格式。
     *
     * <p>示例：
     * [{"start":0,"end":4,"keyword":"银行卡号"}]</p>
     */
    @TableField(value = "keyword_ranges")
    private String keywordRanges;

    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
