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
}
