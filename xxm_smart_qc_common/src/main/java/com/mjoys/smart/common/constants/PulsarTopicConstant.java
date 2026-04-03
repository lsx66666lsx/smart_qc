package com.mjoys.smart.common.constants;

public class PulsarTopicConstant {
    //AI外呼数据追加
    public static final String AI_DIAL_DATA_ADDITIONAL_TOPIC = "robotDialResultMsgTopic";
    //人工外呼数据追加
    public static final String CRM_DIAL_DATA_ADDITIONAL_TOPIC = "manualDialResultTopic";

    //单个外呼数据质检
    public static final String DIAL_QUALITY_CHECK_TOPIC = "dialQualityCheckTopic";
    //外呼数据批量质检
    public static final String DIAL_BATCH_QUALITY_CHECK_TOPIC = "dialBatchQualityCheckTopic";

    //对手动上传录音进行录音分析
    public static final String RECORD_ANALY_TOPIC = "recordAnalyTopic";
    //对手动上传录音进行批量录音分析
    public static final String RECORD_BATCH_ANALY_TOPIC = "recordBatchAnalyTopic";

    //对录音文本进行关键字匹配的topic和subscriptionName
    public static final String RECORD_KEYWORD_MATCH_TOPIC = "recordKeywordMatchTopic";
    public static final String RECORD_KEYWORD_MATCH_SUBSCRIPTION = "key-word-match-subscription";

}
