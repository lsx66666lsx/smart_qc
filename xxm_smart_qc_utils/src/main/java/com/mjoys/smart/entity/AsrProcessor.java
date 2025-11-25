package com.mjoys.smart.entity;

import com.alibaba.fastjson.JSON;
import com.mjoys.smart.entity.asr.AsrResult;
import com.mjoys.smart.entity.asr.ConversationSegment;
import com.mjoys.smart.entity.asr.MergedSegment;
import com.mjoys.smart.entity.asr.Sentence;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AsrProcessor {

    // ======================= 时间格式化 =======================

    /**
     * 将毫秒转换为 时:分:秒.毫秒 格式
     */
    public static String formatTime(long ms) {
        double seconds = ms / 1000.0;
        long minutes = (long) (seconds / 60.0);
        long hours = minutes / 60;
        long minPart = minutes % 60;
        double secPart = seconds % 60;
        return String.format("%02d:%02d:%06.3f", hours, minPart, secPart);
    }

    // ======================= 分段逻辑 =======================

    /**
     * 根据字间隔将单个句子拆分成多个段落
     */
    public static List<Sentence> splitSentenceByWordGaps(Sentence sentence, int wordGapThreshold) {
        if (sentence.ts_list == null || sentence.ts_list.size() <= 1) {
            return Collections.singletonList(sentence);
        }

        String text = sentence.text_seg != null ? sentence.text_seg.replace(" ", "") : "";
        char[] chars = text.toCharArray();

        if (chars.length != sentence.ts_list.size()) {
            // 字数与时间戳数量不匹配，直接返回原句
            return Collections.singletonList(sentence);
        }

        List<Sentence> segments = new ArrayList<>();

        int currentStartIdx = 0;
        int currentEndIdx = 0;

        for (int i = 1; i < sentence.ts_list.size(); i++) {
            long[] prev = sentence.ts_list.get(i - 1);
            long[] curr = sentence.ts_list.get(i);
            long gap = curr[0] - prev[1];

            if (gap > wordGapThreshold) {
                // 生成当前段
                Sentence seg = buildSubSentence(sentence, chars, currentStartIdx, currentEndIdx,
                        currentEndIdx < chars.length - 1 ? "" : sentence.punc);
                segments.add(seg);

                // 新段起点
                currentStartIdx = i;
                currentEndIdx = i;
            } else {
                currentEndIdx = i;
            }
        }

        // 最后一个段
        if (currentStartIdx <= chars.length - 1) {
            Sentence seg = buildSubSentence(sentence, chars, currentStartIdx, currentEndIdx, sentence.punc);
            segments.add(seg);
        }

        return segments;
    }

    private static Sentence buildSubSentence(Sentence original, char[] chars, int startIdx, int endIdx, String punc) {
        Sentence seg = new Sentence();
        String subText = new String(chars, startIdx, endIdx - startIdx + 1);
        seg.text_seg = subText;
        seg.punc = punc;
        seg.ts_list = new ArrayList<>();

        for (int i = startIdx; i <= endIdx; i++) {
            long[] ts = original.ts_list.get(i);
            seg.ts_list.add(ts);
        }

        if (!seg.ts_list.isEmpty()) {
            seg.start = seg.ts_list.get(0)[0];
            seg.end = seg.ts_list.get(seg.ts_list.size() - 1)[1];
        } else {
            seg.start = original.start;
            seg.end = original.end;
        }

        return seg;
    }

    /**
     * 合并相邻的句子，根据时间间隔判断是否需要分段，同时处理字间隔分段
     */
    public static List<MergedSegment> mergeAdjacentSentences(List<Sentence> sentences,
                                                             int maxGap,
                                                             int wordGapThreshold) {
        if (sentences == null || sentences.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 先对每个句子进行字间隔分段
        List<Sentence> allSegments = new ArrayList<>();
        for (Sentence s : sentences) {
            allSegments.addAll(splitSentenceByWordGaps(s, wordGapThreshold));
        }

        if (allSegments.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 再按时间合并相邻段
        List<MergedSegment> merged = new ArrayList<>();

        Sentence first = allSegments.get(0);
        MergedSegment current = new MergedSegment();
        current.start = first.start;
        current.end = first.end;
        current.textSegments.add(first.text_seg != null ? first.text_seg : "");
        current.puncs.add(first.punc != null ? first.punc : "");
        if (first.ts_list != null) {
            current.tsList.addAll(first.ts_list);
        }

        for (int i = 1; i < allSegments.size(); i++) {
            Sentence prev = allSegments.get(i - 1);
            Sentence curr = allSegments.get(i);

            long gapBetween = curr.start - prev.end;
            boolean needSegment = gapBetween > maxGap;

            if (!needSegment) {
                // 合并
                current.end = curr.end;
                current.textSegments.add(curr.text_seg != null ? curr.text_seg : "");
                current.puncs.add(curr.punc != null ? curr.punc : "");
                if (curr.ts_list != null) {
                    current.tsList.addAll(curr.ts_list);
                }
            } else {
                // 结束当前段，开始新段
                merged.add(current);

                current = new MergedSegment();
                current.start = curr.start;
                current.end = curr.end;
                current.textSegments.add(curr.text_seg != null ? curr.text_seg : "");
                current.puncs.add(curr.punc != null ? curr.punc : "");
                if (curr.ts_list != null) {
                    current.tsList.addAll(curr.ts_list);
                }
            }
        }
        merged.add(current);
        return merged;
    }

    /**
     * 分析字之间的时间间隔
     */
    public static List<Long> analyzeWordGaps(List<long[]> tsList) {
        List<Long> gaps = new ArrayList<>();
        if (tsList == null || tsList.size() <= 1) {
            return gaps;
        }
        for (int i = 1; i < tsList.size(); i++) {
            long[] prev = tsList.get(i - 1);
            long[] curr = tsList.get(i);
            gaps.add(curr[0] - prev[1]);
        }
        return gaps;
    }

    // ======================= 打印单通道结果 =======================

    public static void printChannelResults(List<Sentence> channelData,
                                           String channelName,
                                           int maxGap,
                                           int wordGapThreshold) {
        System.out.println();
        System.out.println("================================================================================");
        System.out.printf("%s 识别结果 (分段阈值: %dms, 字间隔阈值: %dms):%n",
                channelName, maxGap, wordGapThreshold);
        System.out.println("================================================================================");

        List<MergedSegment> mergedSegments = mergeAdjacentSentences(channelData, maxGap, wordGapThreshold);

        for (int idx = 0; idx < mergedSegments.size(); idx++) {
            MergedSegment seg = mergedSegments.get(idx);
            String startTime = formatTime(seg.start);
            String endTime = formatTime(seg.end);

            StringBuilder fullTextBuilder = new StringBuilder();
            for (int i = 0; i < seg.textSegments.size(); i++) {
                String t = seg.textSegments.get(i) != null ? seg.textSegments.get(i) : "";
                String p = seg.puncs.get(i) != null ? seg.puncs.get(i) : "";
                fullTextBuilder.append(t).append(p);
            }
            String fullText = fullTextBuilder.toString();

            // 判断分段类型
            String segmentType;
            if (seg.textSegments.size() > 1) {
                segmentType = "VAD分段";
            } else {
                int originalSentenceCount = 0;
                for (Sentence s : channelData) {
                    if (s.start <= seg.start && seg.start <= s.end) {
                        originalSentenceCount++;
                    }
                }
                segmentType = (originalSentenceCount == 1) ? "字间隔分段" : "VAD分段";
            }

            System.out.printf("%n段落 %d (%s):%n", idx + 1, segmentType);
            System.out.printf("时间: %s - %s (时长: %dms)%n", startTime, endTime, seg.end - seg.start);
            System.out.println("完整文本: " + fullText);

            if (seg.tsList != null && !seg.tsList.isEmpty()) {
                List<Long> gaps = analyzeWordGaps(seg.tsList);
                if (!gaps.isEmpty()) {
                    double avgGap = gaps.stream().mapToLong(Long::longValue).average().orElse(0.0);
                    long maxGapVal = gaps.stream().mapToLong(Long::longValue).max().orElse(0L);
                    System.out.printf("字间隔分析: 平均%.1fms, 最大%dms%n", avgGap, maxGapVal);

                    List<Integer> largeGapPos = new ArrayList<>();
                    for (int i = 0; i < gaps.size(); i++) {
                        if (gaps.get(i) > wordGapThreshold) {
                            largeGapPos.add(i);
                        }
                    }
                    if (!largeGapPos.isEmpty()) {
                        System.out.println("发现较大间隔的位置:");
                        for (int pos : largeGapPos) {
                            System.out.printf("  第%d个字后: %dms%n", pos + 1, gaps.get(pos));
                        }
                    }
                }

                // 打印详细时间戳
                System.out.println("详细时间戳:");
                int currentPos = 0;
                for (int i = 0; i < seg.textSegments.size(); i++) {
                    String t = seg.textSegments.get(i) != null ? seg.textSegments.get(i) : "";
                    int wordCount = t.length();
                    List<long[]> subList = new ArrayList<>();
                    for (int j = currentPos; j < currentPos + wordCount && j < seg.tsList.size(); j++) {
                        subList.add(seg.tsList.get(j));
                    }
                    if (!subList.isEmpty()) {
                        System.out.print("  子句 " + (i + 1) + ": ");
                        for (long[] ts : subList) {
                            String tsStart = formatTime(ts[0]);
                            String tsEnd = formatTime(ts[1]);
                            System.out.print("[" + tsStart + "-" + tsEnd + "] ");
                        }
                        String p = seg.puncs.get(i) != null ? seg.puncs.get(i) : "";
                        System.out.println(t + p);
                        currentPos += wordCount;
                    }
                }
            }
        }
    }

    // ======================= 合并双通道对话 =======================

    public static List<ConversationSegment> mergeConversationByTimeWithSegments(AsrResult data,
                                                                                int maxGap,
                                                                                int wordGapThreshold) {
        List<MergedSegment> channel1Segments = mergeAdjacentSentences(
                data.stamp_sents != null ? data.stamp_sents : Collections.emptyList(),
                maxGap,
                wordGapThreshold
        );
        List<MergedSegment> channel2Segments = mergeAdjacentSentences(
                data.stamp_sents_channel_two != null ? data.stamp_sents_channel_two : Collections.emptyList(),
                maxGap,
                wordGapThreshold
        );

        List<ConversationSegment> all = new ArrayList<>();

        // 通道1：客户
        for (MergedSegment seg : channel1Segments) {
            ConversationSegment cs = new ConversationSegment();
            cs.channel = "客户";
            cs.start = seg.start;
            cs.end = seg.end;

            StringBuilder fullText = new StringBuilder();
            for (int i = 0; i < seg.textSegments.size(); i++) {
                String t = seg.textSegments.get(i) != null ? seg.textSegments.get(i) : "";
                String p = seg.puncs.get(i) != null ? seg.puncs.get(i) : "";
                fullText.append(t).append(p);
            }
            cs.text = fullText.toString();

            String segmentType;
            if (seg.textSegments.size() > 1) {
                segmentType = "多句合并";
            } else {
                boolean fromWordSplit = false;
                if (data.stamp_sents != null) {
                    for (Sentence s : data.stamp_sents) {
                        if (s.start <= seg.start && seg.start <= s.end && s.ts_list != null && s.ts_list.size() > 1) {
                            fromWordSplit = true;
                            break;
                        }
                    }
                }
                segmentType = fromWordSplit ? "字间隔分段" : "单句";
            }
            cs.segmentType = segmentType;
            all.add(cs);
        }

        // 通道2：客服
        for (MergedSegment seg : channel2Segments) {
            ConversationSegment cs = new ConversationSegment();
            cs.channel = "客服";
            cs.start = seg.start;
            cs.end = seg.end;

            StringBuilder fullText = new StringBuilder();
            for (int i = 0; i < seg.textSegments.size(); i++) {
                String t = seg.textSegments.get(i) != null ? seg.textSegments.get(i) : "";
                String p = seg.puncs.get(i) != null ? seg.puncs.get(i) : "";
                fullText.append(t).append(p);
            }
            cs.text = fullText.toString();

            String segmentType;
            if (seg.textSegments.size() > 1) {
                segmentType = "多句合并";
            } else {
                boolean fromWordSplit = false;
                if (data.stamp_sents_channel_two != null) {
                    for (Sentence s : data.stamp_sents_channel_two) {
                        if (s.start <= seg.start && seg.start <= s.end && s.ts_list != null && s.ts_list.size() > 1) {
                            fromWordSplit = true;
                            break;
                        }
                    }
                }
                segmentType = fromWordSplit ? "字间隔分段" : "单句";
            }
            cs.segmentType = segmentType;
            all.add(cs);
        }

        // 按开始时间排序
        all.sort(Comparator.comparingLong(o -> o.start));
        return all;
    }

    // ======================= 主流程 =======================

    public static String processAudioFile(AsrResult asrResult) {
        // 1. 调用ASR接口
        if (asrResult == null) {
            System.out.println("ASR识别失败，程序退出");
            return null;
        }

        // 2. 显示原始数据摘要
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("ASR识别结果摘要:");
        System.out.println("================================================================================");
        System.out.println("音频文件: " + (asrResult.wav_name != null ? asrResult.wav_name : "未知"));
        System.out.println("模式: " + (asrResult.mode != null ? asrResult.mode : "未知"));
        System.out.println("是否最终结果: " + (asrResult.is_final != null ? asrResult.is_final : "未知"));
        int c1Count = asrResult.stamp_sents != null ? asrResult.stamp_sents.size() : 0;
        int c2Count = asrResult.stamp_sents_channel_two != null ? asrResult.stamp_sents_channel_two.size() : 0;
        System.out.println("通道1句子数: " + c1Count);
        System.out.println("通道2句子数: " + c2Count);

        // 3. 分别处理两个通道
        if (asrResult.stamp_sents != null && !asrResult.stamp_sents.isEmpty()) {
            printChannelResults(asrResult.stamp_sents, "通道1 (客户)", 2000, 1000);
        }
        if (asrResult.stamp_sents_channel_two != null && !asrResult.stamp_sents_channel_two.isEmpty()) {
            printChannelResults(asrResult.stamp_sents_channel_two, "通道2 (客服)", 2000, 1000);
        }

        // 4. 按时间顺序合并对话
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("按时间顺序的完整对话 (分段后):");
        System.out.println("================================================================================");

        List<ConversationSegment> conversation = mergeConversationByTimeWithSegments(asrResult, 2000, 1000);
        for (int i = 0; i < conversation.size(); i++) {
            ConversationSegment seg = conversation.get(i);
            String startTime = formatTime(seg.start);
            String marker = "[" + seg.segmentType + "]";
            System.out.printf("%n%2d. [%s] %s %s: %s%n",
                    i + 1, startTime, marker, seg.channel, seg.text);
        }

        // 5. 统计信息
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("分段统计信息:");
        System.out.println("================================================================================");

        int channel1Original = asrResult.stamp_sents != null ? asrResult.stamp_sents.size() : 0;
        int channel2Original = asrResult.stamp_sents_channel_two != null ? asrResult.stamp_sents_channel_two.size() : 0;
        int channel1Merged = mergeAdjacentSentences(
                asrResult.stamp_sents != null ? asrResult.stamp_sents : Collections.emptyList(),
                2000, 1000).size();
        int channel2Merged = mergeAdjacentSentences(
                asrResult.stamp_sents_channel_two != null ? asrResult.stamp_sents_channel_two : Collections.emptyList(),
                2000, 1000).size();

        System.out.printf("通道1: 原始%d句 → 合并后%d段%n", channel1Original, channel1Merged);
        System.out.printf("通道2: 原始%d句 → 合并后%d段%n", channel2Original, channel2Merged);
        System.out.printf("总段落数: %d%n", channel1Merged + channel2Merged);

        // 6. 字间隔分段详情
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("字间隔分段详情:");
        System.out.println("================================================================================");

        for (String chName : new String[]{"通道1", "通道2"}) {
            List<Sentence> channelData = "通道1".equals(chName)
                    ? asrResult.stamp_sents
                    : asrResult.stamp_sents_channel_two;
            if (channelData == null || channelData.isEmpty()) {
                continue;
            }
            int wordSplitCount = 0;
            for (Sentence sentence : channelData) {
                if (sentence.ts_list != null && sentence.ts_list.size() > 1) {
                    List<Long> gaps = analyzeWordGaps(sentence.ts_list);
                    List<Long> largeGaps = new ArrayList<>();
                    for (Long g : gaps) {
                        if (g > 1000) {
                            largeGaps.add(g);
                        }
                    }
                    if (!largeGaps.isEmpty()) {
                        wordSplitCount += largeGaps.size();
                        String text = sentence.text_seg != null ? sentence.text_seg : "";
                        System.out.printf("%s 句子 '%s' 有 %d 处字间隔超过1秒%n",
                                chName, text, largeGaps.size());
                    }
                }
            }
            System.out.printf("%s 总共需要 %d 处字间隔分段%n", chName, wordSplitCount);
        }

        return JSON.toJSONString(conversation);
    }
}