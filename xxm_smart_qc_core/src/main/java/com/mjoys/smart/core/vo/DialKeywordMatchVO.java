package com.mjoys.smart.core.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 外呼关键词匹配结果返回对象。
 *
 * <p>这个对象按“句子”维度返回，是给前端直接展示和高亮使用的。</p>
 */
@Data
@Accessors(chain = true)
public class DialKeywordMatchVO {
    /**
     * 原始对话列表中的句子下标，从0开始。
     */
    private Integer sentenceIndex;

    /**
     * 当前句子的原始文本。
     */
    private String keywordText;

    /**
     * 当前句子命中的关键词集合，已去重。
     */
    private List<String> matchedKeywords;

    /**
     * 当前句子触发的规则编号集合。
     */
    private List<String> ruleCodes;

    /**
     * 前端高亮所需的位置区间。
     */
    private List<KeywordRangeVO> keywordRanges;
}
