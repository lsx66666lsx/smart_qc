package com.mjoys.smart.core.service.biz.keyword;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 标准化文本对象。
 *
 * <p>normalizedText 用于真正执行匹配；</p>
 * <p>normIndexToRawIndex 用于把命中位置映射回原文。</p>
 */
@Getter
@AllArgsConstructor
public class NormalizedText {
    private final String normalizedText;
    private final List<Integer> normIndexToRawIndex;
}
