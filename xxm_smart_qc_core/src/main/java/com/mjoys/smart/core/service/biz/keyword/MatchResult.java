package com.mjoys.smart.core.service.biz.keyword;

import com.mjoys.smart.core.vo.KeywordRangeVO;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 当前规则在当前句子上的匹配结果。
 *
 * <p>包含两部分：</p>
 * <p>1. 命中的关键词</p>
 * <p>2. 每个关键词命中的原文位置</p>
 */
@Getter
@AllArgsConstructor
public class MatchResult {
    private final List<String> matchedKeywords;
    private final List<KeywordRangeVO> keywordRanges;

    public boolean matched() {
        return !matchedKeywords.isEmpty();
    }
}
