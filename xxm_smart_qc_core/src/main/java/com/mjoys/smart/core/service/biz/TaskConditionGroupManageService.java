package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.smart.core.entity.FieldMetadataEntity;
import com.mjoys.smart.core.entity.TaskConditionEntity;
import com.mjoys.smart.core.entity.TaskConditionGroupEntity;
import com.mjoys.smart.core.service.db.FieldMetadataService;
import com.mjoys.smart.core.service.db.TaskConditionGroupService;
import com.mjoys.smart.core.service.db.TaskConditionService;
import com.mjoys.smart.feign.entity.Condition;
import com.mjoys.smart.feign.entity.ConditionGroup;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskConditionGroupManageService {
    @Resource
    private TaskConditionGroupService ruleConditionGroupService;

    @Resource
    private TaskConditionService taskConditionService;

    @Resource
    private FieldMetadataService fieldMetadataService;
    //获取某任务的条件组信息
    public List<ConditionGroup> getConditionGroupByTaskId(Integer taskId) {
        //根据任务id获取任务条件组信息
        List<TaskConditionGroupEntity> ruleConditionGroupList=ruleConditionGroupService.getConditionGroupInfoByTaskId(taskId);
        if (ruleConditionGroupList == null && ruleConditionGroupList.size() == 0) {
            log.info("任务{}没有规则条件组",taskId);
            return new ArrayList<>();
        }
        //创建条件组，后续用于响应
        List<ConditionGroup> conditionGroupList = new ArrayList<>();
        //获取所有的字段数据、以及映射map（字段id，字段数据）
        List<FieldMetadataEntity> fieldMetadataList = fieldMetadataService.list();
        Map<Integer, FieldMetadataEntity> map = fieldMetadataList.stream().collect(
                Collectors.toMap(
                        FieldMetadataEntity::getId,
                        Function.identity()
                )
        );
        for (TaskConditionGroupEntity taskConditionGroup : ruleConditionGroupList) {
            //创建条件组（用于后续加入到conditionGroupList中）
            ConditionGroup conditionGroup = new ConditionGroup();
            //获取该条件组下的条件集合信息
            List<TaskConditionEntity> ruleConditionList = taskConditionService.getConditionInfoByGroupId(taskConditionGroup.getId());
            if (ruleConditionList == null && ruleConditionList.size() == 0) {
                log.info("任务条件组{}没有条件",taskConditionGroup.getId());
                continue;
            }
            //组装各个条件字段信息
            List<Condition> conditionList = ruleConditionList.stream().map(taskCondition -> {
                //创建条件对象，（用于后续加入到conditionGroup中）
                Condition condition = new Condition();
                FieldMetadataEntity fieldMetadataEntity = map.get(taskCondition.getFieldId());
                condition.setFieldCode(fieldMetadataEntity.getFieldCode())
                        .setFieldLabel(fieldMetadataEntity.getFieldLabelCn())
                        .setFieldType(ConditionEnum.FieldType.getDescByKey(fieldMetadataEntity.getFieldType()))
                        .setOperator(taskCondition.getOperator())
                        .setValue(taskCondition.getValue())
                        .setPriority(taskCondition.getPriority());
                return condition;
            }).collect(Collectors.toList());
            conditionGroup.setGroupId(taskConditionGroup.getId())
                    .setPriority(taskConditionGroup.getPriority())
                    .setConditions(conditionList);
            conditionGroupList.add(conditionGroup);
        }
        return conditionGroupList;
    }
}
