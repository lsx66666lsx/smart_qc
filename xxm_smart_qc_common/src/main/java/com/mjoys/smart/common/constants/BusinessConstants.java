package com.mjoys.smart.common.constants;

public class BusinessConstants {
    public  final class ModelConstants {
        //模型类型（0-AI模型，1-人工模型）
        public static final Integer MODEL_TYPE_AI = 0;
        public static final Integer MODEL_TYPE_MANUAL = 1;
        //模型是否删除 0-未删除
        public static final Integer MODEL_ENABLE_STATUS = 0;
    }

    /**
     * 规则未删除
     */
    public final class RuleConstants {
        //规则是否删除 0-未删除
        public static final Integer RULE_ENABLE_STATUS = 0;
    }

    public final class SecurityConstants {
        public static final String FROM = "from";
        public static final String FROM_IN = "in";
    }
    public final class TaskConstants {
        //质检类型（0-AI质检，1-人工质检）
        public static final Integer AI_QC_TYPE = 0;
        public static final Integer MANUAL_QC_TYPE = 1;
        //质检任务对象（0-人机协同录音，1-人工外呼录音，2-手动上传录音）
        public static final Integer AI_QC_Object = 0;
        public static final Integer MANUAL_QC_Object = 1;
        public static final Integer UPLOAD_QC_Object = 2;
        //是否追加数据（0-否，1-是）
        public static final Integer isNotAdditional = 0;
        public static final Integer isAdditional = 1;
        //任务AI质检状态 0-未开始，1-执行中，2-暂停，3-完成
        public static final Integer AI_TASK_STATUS_WAIT = 0;
        public static final Integer AI_TASK_STATUS_RUNNING = 1;
        public static final Integer AI_TASK_STATUS_STOP = 2;
        public static final Integer AI_TASK_STATUS_FINISH = 3;
        //任务人工质检状态 0-未开始，1-执行中，2-暂停，3-完成
        public static final Integer MANUAL_TASK_STATUS_WAIT = 0;
        public static final Integer MANUAL_TASK_STATUS_RUNNING = 1;
        public static final Integer MANUAL_TASK_STATUS_STOP = 2;
        public static final Integer MANUAL_TASK_STATUS_FINISH = 3;

        public static final String TASK_NUMBER_PRE="QT";
        public static final String TASK_COUNT_PRE="task:redis:";

        //质检任务暂停的开始停止标识
        public static final String TASK_START_STOP = "qc:task:start:stop:";
        //质检任务暂停的开始停止标识的时间
        public static final Integer TASK_START_STOP_HOUR_TIME= 1;


    }
    public final class TaskDetailConstants {
        public static final Integer TASK_DETAIL_MAX_RETRIES = 3;
        //每个任务可以存储任务详情的最大数量
        public static final Integer TASK_DETAIL_Max_DATA_COUNT = 10000;
        public static final Integer TASK_DETAIL_QUERY_BATCH_COUNT = 2000;
        //质检类型（0-AI质检，1-人工质检）
        public static final Integer AI_QC_TYPE = 0;
        public static final Integer MANUAL_QC_TYPE = 1;
        //质检对象（0-人机协同录音，1-人工外呼录音，2-手动上传录音）
        public static final Integer AI_QC_Object = 0;
        public static final Integer MANUAL_QC_Object = 1;
        public static final Integer UPLOAD_QC_Object = 2;
        //AI质检状态（0-未完成，1-已失败，2-已完成）
        public static final Integer AI_QC_STATUS_RUNNING = 0;
        public static final Integer AI_QC_STATUS_FAIL = 1;
        public static final Integer AI_QC_STATUS_FINISH = 2;
        //人工质检状态
        public static final Integer MANUAL_QC_STATUS_RUNNING = 0;
        public static final Integer MANUAL_QC_STATUS_FINISH = 1;
        //是否人工修改（0-未修改，1-已修改）
        public static final Integer MANUAL_QC_STATUS_NOT_MODIFY = 0;
        public static final Integer MANUAL_QC_STATUS_MODIFY = 1;
    }
    public final class FieldMetadataConstants {
        public static final String NOT_OPERABLE = "0";
        public static final String OPERABLE = "1";
    }
    public final class TaskDetailResultConstants {
        public static final Integer AI_QC_RESULT_TYPE = 0;
        public static final Integer MANUAL_QC_RESULT_TYPE = 1;
    }
    public final class FileUploadConstants {
        // 允许上传的文件扩展名
        public static final String[] ALLOWED_FILE_EXTENSIONS = {"zip", "mp3", "wav"};
        // 音频文件最大大小限制（500MB）
        public static final long MAX_FILE_SIZE = 500 * 1024 * 1024; // 500MB
        // 音频文件分片大小阈值（10MB）
        public static final long CHUNK_SIZE_THRESHOLD = 10 * 1024 * 1024; // 10MB
        // 音频文件分片大小（10MB）
        public static final long CHUNK_SIZE = 10 * 1024 * 1024; // 10MB
    }
    public final class ThreadPoolConstants {
        public static final int BATCH_SIZE = 16;
    }
    public final class RedisConstants{
        /**
         * 模型redis缓存key
         */
        public static final String TASK_KEY = "task";
        public static final String TASK_DETAIL_KEY = "taskDetail";
    }
    public final class KeyWordMatchConstants {
        //关键词匹配结果保存批次大小
        public static final int KEYWORD_RESULT_SAVE_BATCH_SIZE = 500;
        /**
         * 关键词匹配消息按固定条数拆分，避免单条消息过大。
         */
        public static final int KEYWORD_MATCH_MESSAGE_SHARD_SIZE = 500;
    }
}
