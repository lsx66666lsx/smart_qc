package com.mjoys.smart.core.service.biz.keyword;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 规则的内部匹配结构。
 *
 * <p>提前把 ruleCode 和关键词列表绑定好，后续逐句匹配时直接使用。</p>
 */
@Getter
@AllArgsConstructor
public class CompiledRule {
    private final String ruleCode;
    private final List<String> keywords;
    private final List<String> normalizedKeywords;
}
