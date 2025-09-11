package com.mjoys.smart.common.constants;

public class RocketmqConstant {
    //AI外呼数据追加
    public static final String AI_DIAL_DATA_ADDITIONAL_TOPIC = "robotDialResultMsgTopic";
    public static final String AI_DIAL_DATA_ADDITIONAL_TEST_TOPIC = "robotDialResultMsgTestTopic";
    //人工外呼数据追加
    public static final String CRM_DIAL_DATA_ADDITIONAL_TOPIC = "manualDialResultTopic";
    //单个外呼数据质检
    public static final String DIAL_QUALITY_CHECK_TOPIC = "dialQualityCheckTopic";
    //外呼数据批量质检
    public static final String DIAL_BATCH_QUALITY_CHECK_TOPIC = "dialBatchQualityCheckTopic";
    //录音质检
    public static final String RECORD_QUALITY_CHECK_TOPIC = "recordQualityCheckTopic";
    //对手动上传录音进行录音分析
    public static final String RECORD_ANALY_TOPIC = "recordAnalyTopic";
    //对手动上传录音进行批量录音分析
    public static final String RECORD_BATCH_ANALY_TOPIC = "recordBatchAnalyTopic";

}
