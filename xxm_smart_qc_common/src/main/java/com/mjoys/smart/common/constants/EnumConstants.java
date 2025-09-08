package com.mjoys.smart.common.constants;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EnumConstants {
    @Getter
    public enum Operator {
        EQUALS("equals", "等于"),
        NOT_EQUALS("not_equals", "不等于"),
        CONTAINS("contains", "包含"),
        NOT_CONTAINS("not_contains", "不包含"),
        GREATER_THAN("greater_than", "大于"),
        LESS_THAN("less_than", "小于");


        private final String code;

        private final String label;

        Operator(String code, String label) {
            this.code = code;
            this.label = label;
        }

        public String getCode() {
            return code;
        }

        public String getLabel() {
            return label;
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
}
