package com.mjoys.smart.common.constants;

public class BusinessConstants {
    /**
     * AI质检
     */
    public static final Integer AI_TYPE = 0;
    /**
     * 人工质检
     */
    public static final Integer MANUAL_TYPE = 1;

    /**
     * 模型未删除
     */
    public static final Integer MODEL_ENABLE_STATUS = 0;
    /**
     * 规则未删除
     */
    public static final Integer RULE_ENABLE_STATUS = 0;

    /**
     * 模型redis缓存key
     */
    public static final String MODEL_CACHE_KEY = "model";

    public final class SecurityConstants {
        public static final String FROM = "from";
        public static final String FROM_IN = "in";
    }
    public final class TaskConstants {
        public static final Integer AI_QC_Object = 0;
        public static final Integer MANUAL_QC_Object = 1;
        public static final Integer UPLOAD_QC_Object = 2;
        public static final Integer isAdditional = 1;
    }

}
