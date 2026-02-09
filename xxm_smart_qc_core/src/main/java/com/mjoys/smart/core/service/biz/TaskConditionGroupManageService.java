package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.smart.common.exception.BusinessException;
import com.mjoys.smart.core.entity.FieldMetadataEntity;
import com.mjoys.smart.core.entity.TaskConditionEntity;
import com.mjoys.smart.core.entity.TaskConditionGroupEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.FieldMetadataService;
import com.mjoys.smart.core.service.db.TaskConditionGroupService;
import com.mjoys.smart.core.service.db.TaskConditionService;
import com.mjoys.smart.entity.Condition;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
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

    @Resource
    private FieldMetadataFeignClient  fieldMetadataFeignClient;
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

    /**
     * 保存任务条件组信息,并返回条件表达式
     * @param taskEntity
     * @param conditionGroups
     * @return
     */
    public String saveConditionGroup(TaskEntity taskEntity, List<ConditionGroup> conditionGroups) {
        String callRange="";
        //优先级
        int priority = 1;
        List<FieldMetadataEntity> fieldMetadataEntityList = fieldMetadataService.list(new QueryWrapper<FieldMetadataEntity>().eq("qc_object", taskEntity.getQcObject())
                .eq("is_operable", BusinessConstants.FieldMetadataConstants.OPERABLE));
        Map<String, FieldMetadataEntity> map = fieldMetadataEntityList.stream().collect(
                Collectors.toMap(
                        FieldMetadataEntity::getFieldCode,
                        Function.identity()
                )
        );
        //创建一个规则响应集合
        List<TaskConditionGroupEntity> ruleConditionGroupList = new ArrayList<>();
        for (ConditionGroup conditionGroup : conditionGroups){
            if (StringUtils.isNotBlank(callRange)){
                callRange=callRange+"\n或\n";
            }
            TaskConditionGroupEntity taskConditionGroupEntity = new TaskConditionGroupEntity();
            taskConditionGroupEntity.setPriority(priority++)
                    .setTaskId(taskEntity.getId());
            //获取该规则组下的条件集合
            List<Condition> conditions = conditionGroup.getConditions();
            if (conditions == null || conditions.size() == 0){
                return callRange;
            }
            //将规则组进行保存
            boolean save = ruleConditionGroupService.save(taskConditionGroupEntity);
            if ( !save){
                log.error("保存规则组失败");
                throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"保存规则组失败");
            }
            int conditionPriority = 1;
            for (int i = 0; i < conditions.size(); i++){
                Condition condition = conditions.get(i);
                FieldMetadataEntity fieldMetadataEntity = map.get(condition.getFieldCode());
                if (fieldMetadataEntity == null){
                    log.error("字段{}不存在",condition.getFieldCode());
                    throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"字段不存在");
                }
                if (!fieldMetadataEntity.getAllowedOperators().contains(condition.getOperator())){
                    log.error("字段{}不支持该操作符{}",condition.getFieldCode(),condition.getOperator());
                    throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"字段不支持该操作符");
                }
                TaskConditionEntity taskConditionEntity = new TaskConditionEntity().setConditionGroupId(taskConditionGroupEntity.getId())
                        .setPriority(conditionPriority++)
                        .setFieldId(fieldMetadataEntity.getId())
                        .setOperator(condition.getOperator())
                        .setValue(condition.getValue());
                boolean save1 = taskConditionService.save(taskConditionEntity);
                if (!save1){
                    log.error("保存规则条件失败");
                    throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"保存规则条件失败");
                }
                if (StringUtils.isNotBlank(callRange)&&i!=0) {
                    callRange = callRange + "且";
                }
                callRange = this.joinWith(callRange, fieldMetadataEntity.getFieldLabelCn(),
                        ConditionEnum.Operator.getEnumByKey(condition.getOperator()).getLabel(),
                        valueReverseDisplay(fieldMetadataEntity, condition.getValue()));
            }
        }
        return callRange;
    }

    /**
     * 反显字段特殊处理
     * @param metadata
     * @param value
     * @return
     */
    private String valueReverseDisplay(FieldMetadataEntity metadata, String value) {
        if (StringUtils.isEmpty(value)) return "";
        //获取坐席名称
//        if ("cust_receiver".equals(metadata.getFieldCode())) {
//            value = Arrays.stream(value.split(","))
//                    .map(str->fieldMetadataFeignClient.querySeatById(Integer.parseInt(str)).getUsername())
//                    .filter(Objects::nonNull)
//                    .collect(Collectors.joining(","));
//        }

        if ("call_type".equals(metadata.getFieldCode())) {
            value = Arrays.stream(value.split(","))
                    .map(this::processSingleCustSourceType)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(","));
        }
        //反显场景和机构
        if ("business_id".equals(metadata.getFieldCode())||"biz_id".equals(metadata.getFieldCode())){
            value = Arrays.stream(value.split(","))
                    .map(str->fieldMetadataFeignClient.queryBusinessById(Integer.parseInt(str) ).getBusinessName())
                    .collect(Collectors.joining(","));
        }
        if ("bank_org".equals(metadata.getFieldCode())||"org_code".equals(metadata.getFieldCode())){
            value = Arrays.stream(value.split(","))
                    .map((str->{
                        String[] parts = str.split("_");
                        if (parts.length == 2) {
                            // 提取 _ 前后的两个数值
                            Integer accountId = Integer.parseInt(parts[0]);
                            String orgCode = parts[1];
                            // 调用 Feign 客户端方法并拼接结果
                            return fieldMetadataFeignClient.queryBankOrgByCode(accountId, orgCode).getName();
                        }
                        return ""; // 如果格式不符合要求，返回空字符串
                    }))
                    .collect(Collectors.joining(","));
        }
        return value;
    }
    private String processSingleCustSourceType(String sv) {
        try {
            return ConditionEnum.AiDialCallType.getEnumByKey(Integer.parseInt(sv)).getDesc();
        } catch (Exception e) {
            log.error("解析客户来源类型失败: {} | {}", sv, e.getMessage());
            return null;
        }
    }

    public String joinWith(String callRange, String fieldLabelCn, String operatorLabel, String value) {
//        String[] values = value.split(",");
        callRange = callRange + fieldLabelCn + operatorLabel + value;
        return callRange;
    }

    public List<TaskConditionGroupEntity> getConditionGroupsByTaskId(Integer taskId) {
        return ruleConditionGroupService.list(new LambdaQueryWrapper<TaskConditionGroupEntity>()
                .eq(TaskConditionGroupEntity::getTaskId, taskId));
    }
}
