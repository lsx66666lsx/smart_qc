package com.mjoys.smart.core.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 关键词高亮区间对象。
 *
 * <p>start 为起始下标，包含当前字符；</p>
 * <p>end 为结束下标的后一位，不包含当前字符；</p>
 * <p>这样可以直接和 Java substring 的区间习惯保持一致。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class KeywordRangeVO {
    /**
     * 原始文本中的起始位置。
     */
    private Integer start;

    /**
     * 原始文本中的结束位置后一位。
     */
    private Integer end;

    /**
     * 当前区间对应的关键词。
     */
    private String keyword;
}
