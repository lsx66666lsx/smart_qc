package com.mjoys.smart.core.service.biz.keyword;

import com.mjoys.smart.core.vo.KeywordRangeVO;
import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 详情查询阶段的临时聚合对象。
 *
 * <p>数据库里是一句文本命中一条规则一行，这里先按句子聚合，
 * 最后再转换成前端真正需要的 DialKeywordMatchVO。</p>
 */
@Getter
public class AggregatedKeywordMatch {
    private Integer sentenceIndex;
    private String keywordText;
    private final Set<String> matchedKeywords = new LinkedHashSet<>();
    private final Set<String> ruleCodes = new LinkedHashSet<>();
    private final Map<String, KeywordRangeVO> keywordRangeMap = new LinkedHashMap<>();

    public void setSentenceIndex(Integer sentenceIndex) {
        this.sentenceIndex = sentenceIndex;
    }

    public void setKeywordText(String keywordText) {
        this.keywordText = keywordText;
    }
}
