package com.mjoys.smart.entity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 表达式中的某条件组
 */
@Data
@Accessors(chain = true)
public class ConditionGroup implements Cloneable {
    // 对应 group_id
    private Integer groupId;

    // 分组执行优先级（数字越小优先级越高）
    @NotNull(message = "优先级不能为空")
    private Integer priority;
    
    @NotEmpty(message = "条件列表不能为空")
    private List<Condition> conditions;

    @Override
    public ConditionGroup clone() {
        ConditionGroup copy = new ConditionGroup();
        if (this.conditions != null) {
            copy.conditions = this.conditions.stream()
                    .map(condition -> {
                        try {
                            Condition newCondition = new Condition();
                            newCondition.setPriority(condition.getPriority())
                                    .setValue(condition.getValue())
                                    .setOperator(condition.getOperator())
                                    .setFieldCode(condition.getFieldCode())
                                    .setFieldLabel(condition.getFieldLabel())
                                    .setFieldType(condition.getFieldType());
                            return newCondition;
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .collect(Collectors.toList());
        }
        return copy;
    }
}