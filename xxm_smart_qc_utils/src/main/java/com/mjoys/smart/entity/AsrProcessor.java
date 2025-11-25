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
import java.util.stream.Collectors;

public class AsrProcessor {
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
        List<String> list= new ArrayList<>();
        list.add("呃");
        list.add("啊");
        List<Sentence> collect = sentences.stream().filter(s -> !list.contains(s.text_seg)).collect(Collectors.toList());
        // 1. 先对每个句子进行字间隔分段
        List<Sentence> allSegments = new ArrayList<>();
        for (Sentence s : collect) {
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

    // ======================= 合并双通道对话 =======================

    public static List<CallRecord> mergeConversationByTimeWithSegments(AsrResult data,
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

        List<CallRecord> all = new ArrayList<>();

        // 通道1：客户
        for (MergedSegment seg : channel1Segments) {
            CallRecord record = new CallRecord();
            record.setRobot( false);
            record.setStart(seg.getStart());
            record.setEnd(seg.getEnd());

            StringBuilder fullText = new StringBuilder();
            for (int i = 0; i < seg.textSegments.size(); i++) {
                String t = seg.textSegments.get(i) != null ? seg.textSegments.get(i) : "";
                String p = seg.puncs.get(i) != null ? seg.puncs.get(i) : "";
                fullText.append(t).append(p);
            }
            record.setCallContent(fullText.toString());
            all.add(record);
        }

        // 通道2：客服
        for (MergedSegment seg : channel2Segments) {
            CallRecord record = new CallRecord();
            record.setRobot( true);
            record.setStart(seg.getStart());
            record.setEnd(seg.getEnd());

            StringBuilder fullText = new StringBuilder();
            for (int i = 0; i < seg.textSegments.size(); i++) {
                String t = seg.textSegments.get(i) != null ? seg.textSegments.get(i) : "";
                String p = seg.puncs.get(i) != null ? seg.puncs.get(i) : "";
                fullText.append(t).append(p);
            }
            record.setCallContent(fullText.toString());
            all.add(record);
        }

        // 按开始时间排序
        all.sort(Comparator.comparingLong(o -> o.getStart()));
        return all;
    }

    // ======================= 主流程 =======================

    public static String processAudioFile(AsrResult asrResult) {
        if (asrResult == null) {
            System.out.println("ASR识别失败，程序退出");
            return null;
        }
        List<CallRecord> callRecords = mergeConversationByTimeWithSegments(asrResult, 2000, 1000);
        return JSON.toJSONString(callRecords);
    }
}