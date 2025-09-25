新增主题和消费者组：
//AI外呼数据追加
主题：robotDialResultMsgTopic（manage中已存在）
消费者组：ai-dial-result-data-additional-consumer-group

//人工外呼数据追加
主题：manualDialResultTopic（manage中已存在）
消费者组：crm-dial-result-data-additional-consumer-group

//单个外呼数据质检
主题：dialQualityCheckTopic
消费者组：dial-quality-check-consumer-group

//外呼数据批量质检
dialBatchQualityCheckTopic
消费者组：dial-batch-quality-check-consumer-group

//对手动上传录音进行录音分析
主题：recordAnalyTopic
消费组：record-analy-consumer-group

//对手动上传录音进行批量录音分析
主题：recordBatchAnalyTopic
消费者组：record-batch-analy-consumer-group


redis中的使用
key:  qc:task:start:stop:taskId(任务id)
value：BusinessConstants.TaskConstants.TASK_STATUS_RUNNING
time: BusinessConstants.TaskConstants.TASK_START_STOP_HOUR_TIME->TimeUnit.HOURS