package com.mjoys.smart.core.service.biz;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.mjoys.smart.core.dto.request.RecordKeywordRequest;
import com.mjoys.smart.core.entity.TaskContentKeywordEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskContentKeywordService;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.vo.DialKeywordMatchVO;
import com.mjoys.smart.core.vo.KeywordRangeVO;
import com.mjoys.smart.core.vo.RuleVO;
import com.mjoys.smart.entity.CallRecordVO;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 外呼文本关键词匹配管理服务。
 *
 * <p>这层服务负责整条关键词匹配链路的核心逻辑：</p>
 * <p>1. 消费监听器传入的关键词匹配请求；</p>
 * <p>2. 根据任务对应的模型加载规则；</p>
 * <p>3. 把对话文本拆成逐句结构并执行关键词匹配；</p>
 * <p>4. 将匹配结果单独落库到文本触发关键词表；</p>
 * <p>5. 在详情查询时再把结果聚合成前端可直接使用的数据结构。</p>
 *
 * <p>之所以单独做一套服务，而不是混到 AI/人工质检结果里，是因为：</p>
 * <p>1. 关键词命中只是文本定位结果，不等同于质检结论；</p>
 * <p>2. 前端高亮需要精确到某一句、某个字符位置，数据结构和质检结果表不同；</p>
 * <p>3. 监听器重复消费时，这里可以独立做幂等处理，互不影响。</p>
 */
@Slf4j
@Service
public class TaskContentKeywordManageService {
    @Resource
    private TaskContentKeywordService taskContentKeywordService;

    @Resource
    private TaskService taskService;

    @Resource
    private RuleManageService ruleManageService;

    /**
     * 批量执行关键词匹配并写入结果表。
     *
     * <p>处理流程：</p>
     * <p>1. 先提取本批请求里的 taskDetailId，并删除旧的关键词结果；</p>
     * <p>2. 再按 taskId 批量查任务，建立 task -> model 的映射；</p>
     * <p>3. 按 modelId 加载当前模型下的全部规则；</p>
     * <p>4. 逐条请求、逐句文本、逐条规则执行匹配；</p>
     * <p>5. 命中的结果按“任务详情 + 句子下标 + 规则”写一行。</p>
     *
     * <p>先删后插的原因是保持幂等：如果消息重复消费，不会产生重复结果。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchMatchAndSave(List<RecordKeywordRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return;
        }

        List<Long> taskDetailIds = requests.stream()
                .map(RecordKeywordRequest::getTaskDetailId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        taskContentKeywordService.removeByTaskDetailIds(taskDetailIds);

        List<Integer> taskIds = requests.stream()
                .map(RecordKeywordRequest::getTaskId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (taskIds.isEmpty()) {
            return;
        }

        Map<Integer, TaskEntity> taskMap = taskService.getTaskByTaskIdList(taskIds).stream()
                .collect(Collectors.toMap(TaskEntity::getId, task -> task));
        Map<Integer, List<CompiledRule>> compiledRulesByModelId = new LinkedHashMap<>();
        List<TaskContentKeywordEntity> entities = new ArrayList<>();

        for (RecordKeywordRequest request : requests) {
            if (request.getTaskId() == null || request.getTaskDetailId() == null) {
                continue;
            }
            TaskEntity taskEntity = taskMap.get(request.getTaskId());
            if (taskEntity == null || taskEntity.getModelId() == null) {
                log.warn("Skip keyword matching because task or model is missing, taskId={}, taskDetailId={}",
                        request.getTaskId(), request.getTaskDetailId());
                continue;
            }

            List<CompiledRule> compiledRules = compiledRulesByModelId.computeIfAbsent(
                    taskEntity.getModelId(),
                    this::loadCompiledRules
            );
            if (compiledRules.isEmpty()) {
                continue;
            }

            entities.addAll(buildKeywordEntities(request, taskEntity.getModelId(), compiledRules));
        }

        if (entities.isEmpty()) {
            log.info("Keyword matching finished with no hits, taskDetailCount={}", taskDetailIds.size());
            return;
        }
        taskContentKeywordService.saveBatch(entities);
        log.info("Keyword matching finished, taskDetailCount={}, matchRecordCount={}", taskDetailIds.size(), entities.size());
    }

    /**
     * 按任务详情查询关键词匹配结果，并聚合成前端展示结构。
     *
     * <p>数据库里是一句文本命中一条规则一行；</p>
     * <p>前端需要的是“一句文本对应一个聚合结果对象”。</p>
     *
     * <p>因此这里按 sentenceIndex 聚合，把：</p>
     * <p>1. 命中的关键词</p>
     * <p>2. 命中的规则编号</p>
     * <p>3. 高亮位置区间</p>
     * <p>合并成一个 DialKeywordMatchVO 返回。</p>
     */
    public List<DialKeywordMatchVO> getKeywordMatchesByTaskDetailId(Long taskDetailId) {
        List<TaskContentKeywordEntity> entities = taskContentKeywordService.listByTaskDetailId(taskDetailId);
        if (entities.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Integer, AggregatedKeywordMatch> grouped = new LinkedHashMap<>();
        for (TaskContentKeywordEntity entity : entities) {
            if (entity.getSentenceIndex() == null) {
                continue;
            }
            AggregatedKeywordMatch aggregated = grouped.computeIfAbsent(
                    entity.getSentenceIndex(),
                    key -> new AggregatedKeywordMatch()
            );
            aggregated.setSentenceIndex(entity.getSentenceIndex());
            if (StringUtils.isBlank(aggregated.getKeywordText())) {
                aggregated.setKeywordText(entity.getKeywordText());
            }
            if (StringUtils.isNotBlank(entity.getRuleCode())) {
                aggregated.getRuleCodes().add(entity.getRuleCode());
            }
            aggregated.getMatchedKeywords().addAll(splitByComma(entity.getRuleKeywords()));
            for (KeywordRangeVO keywordRange : parseKeywordRanges(entity.getKeywordRanges())) {
                aggregated.getKeywordRangeMap().putIfAbsent(buildRangeKey(keywordRange), keywordRange);
            }
        }

        List<DialKeywordMatchVO> result = new ArrayList<>();
        for (AggregatedKeywordMatch aggregated : grouped.values()) {
            List<KeywordRangeVO> ranges = new ArrayList<>(aggregated.getKeywordRangeMap().values());
            ranges.sort(Comparator.comparing(KeywordRangeVO::getStart).thenComparing(KeywordRangeVO::getEnd));
            for (KeywordRangeVO range : ranges) {
                if (StringUtils.isNotBlank(range.getKeyword())) {
                    aggregated.getMatchedKeywords().add(range.getKeyword());
                }
            }
            result.add(new DialKeywordMatchVO()
                    .setSentenceIndex(aggregated.getSentenceIndex())
                    .setKeywordText(aggregated.getKeywordText())
                    .setMatchedKeywords(new ArrayList<>(aggregated.getMatchedKeywords()))
                    .setRuleCodes(new ArrayList<>(aggregated.getRuleCodes()))
                    .setKeywordRanges(ranges));
        }
        return result;
    }

    /**
     * 构建某一条请求的全部命中结果。
     *
     * <p>这里会把 content 解析成 List<CallRecordVO>，然后逐句匹配。</p>
     * <p>每一句话只要命中某条规则，就会生成一条 TaskContentKeywordEntity。</p>
     */
    private List<TaskContentKeywordEntity> buildKeywordEntities(RecordKeywordRequest request,
                                                                Integer modelId,
                                                                List<CompiledRule> compiledRules) {
        List<CallRecordVO> callRecords = parseCallRecords(request);
        if (callRecords.isEmpty()) {
            return Collections.emptyList();
        }

        List<TaskContentKeywordEntity> entities = new ArrayList<>();
        for (int sentenceIndex = 0; sentenceIndex < callRecords.size(); sentenceIndex++) {
            String callContent = callRecords.get(sentenceIndex).getCallContent();
            if (StringUtils.isBlank(callContent)) {
                continue;
            }

            /**
             * 匹配时会先把文本做标准化：
             * 1. 全角转半角
             * 2. 英文转小写
             * 3. 去掉空格和标点
             *
             * 但前端高亮又必须基于原始文本位置，因此这里会同时保留
             * “标准化文本 -> 原始文本下标”的映射关系。
             */
            NormalizedText normalizedText = normalizeWithIndex(callContent);
            if (StringUtils.isBlank(normalizedText.getNormalizedText())) {
                continue;
            }

            for (CompiledRule compiledRule : compiledRules) {
                MatchResult matchResult = matchKeywords(normalizedText, compiledRule);
                if (!matchResult.matched()) {
                    continue;
                }
                entities.add(new TaskContentKeywordEntity()
                        .setTaskId(request.getTaskId())
                        .setTaskDetailId(request.getTaskDetailId())
                        .setModelId(modelId)
                        .setRuleCode(compiledRule.getRuleCode())
                        .setSentenceIndex(sentenceIndex)
                        .setKeywordText(callContent)
                        .setRuleKeywords(String.join(",", matchResult.getMatchedKeywords()))
                        .setKeywordRanges(JSON.toJSONString(matchResult.getKeywordRanges())));
            }
        }
        return entities;
    }

    /**
     * 加载某个模型下的全部规则，并提前拆分关键词。
     *
     * <p>这里没有做缓存，但同一个批次内只会按 modelId 加载一次。</p>
     */
    private List<CompiledRule> loadCompiledRules(Integer modelId) {
        return ruleManageService.getRulesByModelId(modelId).stream()
                .map(this::compileRule)
                .filter(rule -> !rule.getKeywords().isEmpty())
                .toList();
    }

    /**
     * 把规则对象转换成内部匹配结构。
     */
    private CompiledRule compileRule(RuleVO ruleVO) {
        return new CompiledRule(ruleVO.getRuleCode(), parseRuleKeywords(ruleVO.getRuleKeywords()));
    }

    /**
     * 把请求中的 content 解析成对话列表。
     *
     * <p>当前业务已确认 content 固定为 List<CallRecordVO> 的 JSON，
     * 因此这里直接按该结构解析，不再兼容纯文本场景。</p>
     */
    private List<CallRecordVO> parseCallRecords(RecordKeywordRequest request) {
        try {
            List<CallRecordVO> callRecords = JSON.parseObject(
                    request.getContent(),
                    new TypeReference<List<CallRecordVO>>() {
                    }
            );
            return callRecords == null ? Collections.emptyList() : callRecords;
        } catch (Exception e) {
            log.error("Failed to parse call records, taskId={}, taskDetailId={}",
                    request.getTaskId(), request.getTaskDetailId(), e);
            return Collections.emptyList();
        }
    }

    /**
     * 计算一条规则在当前句子上的命中结果。
     *
     * <p>规则命中逻辑：只要当前规则下任意一个关键词命中，
     * 就认为该规则命中。</p>
     *
     * <p>matchedKeywords 使用 LinkedHashSet 是为了：</p>
     * <p>1. 自动去重</p>
     * <p>2. 保留首次命中的顺序，便于前端展示</p>
     */
    private MatchResult matchKeywords(NormalizedText normalizedText, CompiledRule compiledRule) {
        LinkedHashSet<String> matchedKeywords = new LinkedHashSet<>();
        List<KeywordRangeVO> keywordRanges = new ArrayList<>();

        for (String keyword : compiledRule.getKeywords()) {
            List<KeywordRangeVO> ranges = findKeywordRanges(normalizedText, keyword);
            if (ranges.isEmpty()) {
                continue;
            }
            matchedKeywords.add(keyword);
            keywordRanges.addAll(ranges);
        }
        keywordRanges.sort(Comparator.comparing(KeywordRangeVO::getStart).thenComparing(KeywordRangeVO::getEnd));
        return new MatchResult(new ArrayList<>(matchedKeywords), keywordRanges);
    }

    /**
     * 查找某个关键词在当前句子中的全部命中位置。
     *
     * <p>当前业务要求：</p>
     * <p>1. 同一个关键词在一句里出现多次，要全部返回；</p>
     * <p>2. 重叠关键词不去重，都要保留。</p>
     *
     * <p>因此每次命中后只向后移动 1 位，而不是直接跳过整个关键词长度。</p>
     */
    private List<KeywordRangeVO> findKeywordRanges(NormalizedText normalizedText, String keyword) {
        String normalizedKeyword = normalizeText(keyword);
        if (StringUtils.isBlank(normalizedKeyword) || StringUtils.isBlank(normalizedText.getNormalizedText())) {
            return Collections.emptyList();
        }

        List<KeywordRangeVO> ranges = new ArrayList<>();
        int fromIndex = 0;
        while (fromIndex < normalizedText.getNormalizedText().length()) {
            int matchIndex = normalizedText.getNormalizedText().indexOf(normalizedKeyword, fromIndex);
            if (matchIndex < 0) {
                break;
            }
            int rawStart = normalizedText.getNormIndexToRawIndex().get(matchIndex);
            int rawEnd = normalizedText.getNormIndexToRawIndex().get(matchIndex + normalizedKeyword.length() - 1) + 1;
            ranges.add(new KeywordRangeVO(rawStart, rawEnd, keyword));
            fromIndex = matchIndex + 1;
        }
        return ranges;
    }

    /**
     * 生成标准化文本，并保留标准化字符在原始文本中的位置。
     *
     * <p>例如：</p>
     * <p>原文：银行卡号后六位是789012，户余额目前有58000元</p>
     * <p>标准化后：银行卡号后六位是789012户余额目前有58000元</p>
     *
     * <p>这样可以在忽略标点和空格的情况下匹配，
     * 同时还能把命中区间准确映射回原文下标，供前端高亮。</p>
     */
    private NormalizedText normalizeWithIndex(String rawText) {
        StringBuilder normalizedText = new StringBuilder();
        List<Integer> normIndexToRawIndex = new ArrayList<>();
        if (rawText == null) {
            return new NormalizedText("", normIndexToRawIndex);
        }

        for (int index = 0; index < rawText.length(); index++) {
            char current = normalizeCharacter(rawText.charAt(index));
            if (!shouldKeep(current)) {
                continue;
            }
            normalizedText.append(Character.toLowerCase(current));
            normIndexToRawIndex.add(index);
        }
        return new NormalizedText(normalizedText.toString(), normIndexToRawIndex);
    }

    /**
     * 只返回标准化后的文本内容，不关心位置映射。
     */
    private String normalizeText(String rawText) {
        return normalizeWithIndex(rawText).getNormalizedText();
    }

    /**
     * 解析规则配置中的关键词。
     *
     * <p>当前主要按换行分隔，同时兼容中英文逗号。</p>
     */
    private List<String> parseRuleKeywords(String ruleKeywords) {
        if (StringUtils.isBlank(ruleKeywords)) {
            return Collections.emptyList();
        }
        return ruleKeywords.lines()
                .flatMap(line -> splitKeywordLine(line).stream())
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();
    }

    private List<String> splitKeywordLine(String line) {
        if (StringUtils.isBlank(line)) {
            return Collections.emptyList();
        }
        String[] parts = line.replace('\uFF0C', ',').split(",");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            if (StringUtils.isNotBlank(part)) {
                result.add(part);
            }
        }
        return result;
    }

    private List<String> splitByComma(String content) {
        if (StringUtils.isBlank(content)) {
            return Collections.emptyList();
        }
        String[] parts = content.replace('\uFF0C', ',').split(",");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            if (StringUtils.isNotBlank(part)) {
                result.add(part.trim());
            }
        }
        return result;
    }

    /**
     * 解析数据库中保存的高亮区间 JSON。
     */
    private List<KeywordRangeVO> parseKeywordRanges(String keywordRanges) {
        if (StringUtils.isBlank(keywordRanges)) {
            return Collections.emptyList();
        }
        try {
            List<KeywordRangeVO> ranges = JSON.parseObject(keywordRanges, new TypeReference<List<KeywordRangeVO>>() {
            });
            return ranges == null ? Collections.emptyList() : ranges;
        } catch (Exception e) {
            log.error("Failed to parse keyword ranges", e);
            return Collections.emptyList();
        }
    }

    /**
     * 构造高亮区间去重键。
     *
     * <p>同一句里多条规则可能产生相同区间，这里按 start + end + keyword 去重。</p>
     */
    private String buildRangeKey(KeywordRangeVO keywordRange) {
        return keywordRange.getStart() + ":" + keywordRange.getEnd() + ":" + keywordRange.getKeyword();
    }

    private char normalizeCharacter(char source) {
        if (source == 12288) {
            return ' ';
        }
        if (source >= 65281 && source <= 65374) {
            return (char) (source - 65248);
        }
        return source;
    }

    private boolean shouldKeep(char current) {
        return Character.isLetterOrDigit(current) || isChinese(current);
    }

    private boolean isChinese(char current) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(current);
        return Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS.equals(block)
                || Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A.equals(block)
                || Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B.equals(block)
                || Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS.equals(block);
    }

    /**
     * 规则的内部匹配结构。
     *
     * <p>提前把 ruleCode 和关键词列表绑定好，后续逐句匹配时直接使用。</p>
     */
    @Getter
    @AllArgsConstructor
    private static class CompiledRule {
        private final String ruleCode;
        private final List<String> keywords;
    }

    /**
     * 当前规则在当前句子上的匹配结果。
     *
     * <p>包含两部分：</p>
     * <p>1. 命中的关键词</p>
     * <p>2. 每个关键词命中的原文位置</p>
     */
    @Getter
    @AllArgsConstructor
    private static class MatchResult {
        private final List<String> matchedKeywords;
        private final List<KeywordRangeVO> keywordRanges;

        private boolean matched() {
            return !matchedKeywords.isEmpty();
        }
    }

    /**
     * 标准化文本对象。
     *
     * <p>normalizedText 用于真正执行匹配；</p>
     * <p>normIndexToRawIndex 用于把命中位置映射回原文。</p>
     */
    @Getter
    @AllArgsConstructor
    private static class NormalizedText {
        private final String normalizedText;
        private final List<Integer> normIndexToRawIndex;
    }

    /**
     * 详情查询阶段的临时聚合对象。
     *
     * <p>数据库里是一句文本命中一条规则一行，这里先按句子聚合，
     * 最后再转换成前端真正需要的 DialKeywordMatchVO。</p>
     */
    @Getter
    private static class AggregatedKeywordMatch {
        private Integer sentenceIndex;
        private String keywordText;
        private final Set<String> matchedKeywords = new LinkedHashSet<>();
        private final Set<String> ruleCodes = new LinkedHashSet<>();
        private final Map<String, KeywordRangeVO> keywordRangeMap = new LinkedHashMap<>();

        private void setSentenceIndex(Integer sentenceIndex) {
            this.sentenceIndex = sentenceIndex;
        }

        private void setKeywordText(String keywordText) {
            this.keywordText = keywordText;
        }
    }
}
