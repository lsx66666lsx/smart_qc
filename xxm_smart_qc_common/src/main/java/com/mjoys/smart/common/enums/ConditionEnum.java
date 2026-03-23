package com.mjoys.smart.common.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ConditionEnum {
    @Getter
    public enum Operator {
        EQUALS("equals", "等于"),
        NOT_EQUALS("not_equals", "不等于"),
        CONTAINS("contains", "包含"),
        NOT_CONTAINS("not_contains", "不包含"),
        GREATER_THAN("greater_than", "大于"),
        LESS_THAN("less_than", "小于"),
        RANGE("range", "介于");


        private final String code;

        private final String label;

        Operator(String code, String label) {
            this.code = code;
            this.label = label;
        }


        public static Operator getEnumByKey(String key) {
            if (StringUtils.isEmpty(key)) {
                return null;
            }
            for (Operator operator : Operator.values()) {
                if (operator.name().equalsIgnoreCase(key)) {
                    return operator;
                }
            }
            return null;
        }

        public static Operator[] getAllEnums() {
            return Operator.values();
        }

        public static List<String> getAllCodes() {
            return Arrays.stream(Operator.values())
                    .map(Operator::getCode)
                    .collect(Collectors.toList());
        }
    }
    @Getter
    public enum FieldType {
        STRING(1, "STRING"),
        NUMBER(2, "NUMBER"),
        DATE(3, "DATE");

        private final Integer key;
        private final String desc;

        FieldType(Integer key, String desc) {
            this.key = key;
            this.desc = desc;
        }
        public static FieldType getEnumByKey(Integer key) {
            if (Objects.isNull(key)) {
                return null;
            }
            for (FieldType fieldType : FieldType.values()) {
                if (fieldType.getKey().equals(key)) {
                    return fieldType;
                }
            }
            return null;
        }
        public static String getDescByKey(Integer key) {
            if (Objects.isNull(key)) {
                return null;
            }
            for (FieldType fieldType : FieldType.values()) {
                if (fieldType.getKey().equals(key)) {
                    return fieldType.getDesc();
                }
            }
            return null;
        }
    }

    @Getter
    public enum AiQCObject {
        CUST_RECEIVER("cust_receiver", "t2");


        private final String key;
        private final String desc;

        AiQCObject(String key, String desc) {
            this.key = key;
            this.desc = desc;
        }
        public static AiQCObject getEnumByKey(String key) {
            if (Objects.isNull(key)) {
                return null;
            }
            for (AiQCObject fieldType : AiQCObject.values()) {
                if (fieldType.getKey().equals(key)) {
                    return fieldType;
                }
            }
            return null;
        }
    }
    @Getter
    public enum AiDialCallType {
        AI_DIAL(2, "AI外呼转人工"),
        ARTIFICIAL_DIAL(3, "人工主动介入");


        private final Integer key;
        private final String desc;


        AiDialCallType(Integer key, String desc) {
            this.key = key;
            this.desc = desc;
        }
        public static AiDialCallType getEnumByKey(Integer key) {
            if (Objects.isNull(key)) {
                return null;
            }
            for (AiDialCallType fieldType : AiDialCallType.values()) {
                if (fieldType.getKey().equals(key)) {
                    return fieldType;
                }
            }
            return null;
        }
    }

    @Getter
    public enum CrmQCObject {
        BIZ_id("biz_id", "t2"),
        CUST_DATA_BATCH_ID("cust_data_batch_id", "t2"),
        CUST_DATA_BATCH("cust_data_batch", "t2"),
        ORG_CODE("org_code", "t2"),
        CUST_RECEIVER("cust_receiver", "t2");


        private final String key;
        private final String desc;

        CrmQCObject(String key, String desc) {
            this.key = key;
            this.desc = desc;
        }
        public static CrmQCObject getEnumByKey(String key) {
            if (Objects.isNull(key)) {
                return null;
            }
            for (CrmQCObject fieldType : CrmQCObject.values()) {
                if (fieldType.getKey().equals(key)) {
                    return fieldType;
                }
            }
            return null;
        }
    }
    @Getter
    public enum UserRoleEnum {

        SUPER_ADMIN(1, "超级管理员"),
        PLATFORM_ADMIN(2, "平台管理员"),
        AI_OPTIMIZER(4, "AI优化师"),

        OPERATIONS_MANAGER(8, "运营经理"),
        DIRECT_SEAT(9, "直营坐席"),
        PLATFORM_OPS_MANAGER(25, "大区经理"),
        QC_INSPECTOR(10001,"质检员");

        private final int id;
        private final String name;

        UserRoleEnum(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        /**
         * 根据ID获取枚举
         */
        public static Optional<UserRoleEnum> fromId(int id) {
            return Arrays.stream(values())
                    .filter(r -> r.id == id)
                    .findFirst();
        }

        /**
         * 根据名称获取枚举（完全匹配）
         */
        public static Optional<UserRoleEnum> fromName(String name) {
            if (name == null) return Optional.empty();
            return Arrays.stream(values())
                    .filter(r -> r.name.equals(name))
                    .findFirst();
        }
    }
    public enum CALL_TYPE  {
        AI_CALL(1,"AI外呼"),AI_TRANS(2,"AI外呼转人工"),TAKE(3,"人工主动介入");
        private int key;
        private String desc;

        CALL_TYPE(int key, String desc) {
            this.key = key;
            this.desc = desc;
        }
    }
}
