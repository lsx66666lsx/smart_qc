package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.smart.core.entity.FieldMetadataEntity;
import com.mjoys.smart.core.service.db.FieldMetadataService;
import com.mjoys.smart.core.vo.AiDialCallTypeResponse;
import com.mjoys.smart.core.vo.FieldMetadataVO;
import com.mjoys.smart.core.vo.OperatorsResponse;
import com.mjoys.smart.entity.Condition;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.entity.UacUserSmartVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.smart.utils.StringHandleUtils;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FieldMetadataManageService {
    @Autowired
    private FieldMetadataService fieldMetadataService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;
    /**
     * 查询所有条件字段信息
     * @return
     */
    public List<FieldMetadataVO> getFileMetadata(Integer qcObject) {
        LambdaQueryWrapper<FieldMetadataEntity> queryWrapper = new LambdaQueryWrapper<FieldMetadataEntity>()
                .eq(FieldMetadataEntity::getQcObject, qcObject)
                .select(FieldMetadataEntity::getId, FieldMetadataEntity::getQcObject,FieldMetadataEntity::getFieldCode, FieldMetadataEntity::getFieldLabelCn,FieldMetadataEntity::getAllowedOperators);

        return fieldMetadataService.list(queryWrapper).stream().map(FieldMetadata -> {
            FieldMetadataVO fieldMetadataVO = new FieldMetadataVO();
            BeanUtil.copyProperties(FieldMetadata, fieldMetadataVO);
            return fieldMetadataVO;
        }).toList();
    }

    public List<OperatorsResponse> getOperatorList() {
        ConditionEnum.Operator operators[] = ConditionEnum.Operator.values();
        List<OperatorsResponse> operatorList = new ArrayList<>();
        for (ConditionEnum.Operator operator : operators) {
            OperatorsResponse operatorsResponse = new OperatorsResponse();
            operatorsResponse.setCode(operator.getCode());
            operatorsResponse.setLabel(operator.getLabel());
            operatorList.add(operatorsResponse);
        }
        return operatorList;
    }

    /**
     * 拼接SQL语句
     * @param conditionGroups
     * @param qcObject
     * @return
     */
    public String generateWhereSql(List<ConditionGroup> conditionGroups,Integer qcObject) {
        // 初始条件，确保WHERE子句始终有效
        StringBuilder whereSql = new StringBuilder("WHERE 1 = 1 AND t1.call_status=1");

        // 处理条件组列表
        if (conditionGroups != null && !conditionGroups.isEmpty()) {
            List<String> groupConditions = new ArrayList<>();

            // 遍历每个条件组(组之间用OR连接)
            for (ConditionGroup group : conditionGroups) {
                if (group.getConditions() == null || group.getConditions().isEmpty()) {
                    continue;
                }

                List<String> singleConditions = new ArrayList<>();
                // 遍历组内条件(条件之间用AND连接)
                for (Condition condition : group.getConditions()) {
                    String conditionSql = buildConditionSql(condition,qcObject);
                    if (conditionSql != null && !conditionSql.isEmpty()) {
                        singleConditions.add(conditionSql);
                    }
                }

                // 拼接组内条件
                if (!singleConditions.isEmpty()) {
                    groupConditions.add("(" + String.join(" AND ", singleConditions) + ")");
                }
            }

            // 拼接所有条件组
            if (!groupConditions.isEmpty()) {
                whereSql.append(" AND (").append(String.join(" OR ", groupConditions)).append(")");
            }
        }
        // 去除WHERE关键字，MP会自动添加
        return whereSql.toString().replaceFirst("(?i)WHERE", "").trim();
    }

    /**
     * 构建单个条件的SQL片段
     */
    private String buildConditionSql(Condition condition,Integer qcObject) {
        // 基础校验
        if (condition == null || condition.getFieldCode() == null || condition.getOperator() == null) {
            return null;
        }
        String fieldCode = condition.getFieldCode();
        String field="";
        String operator = condition.getOperator();
        Object value = condition.getValue();
        String fieldType = condition.getFieldType();

        //获取用户信息(因传过来的是坐席id，但是数据库存的是坐席名称)
        //todo 坐席是一个集合，需要改成批量获取
        if (StringUtils.equals(fieldCode,"cust_receiver")){
            String receiverName = Arrays.stream(condition.getValue().split(","))
                    .map(str -> fieldMetadataFeignClient.querySeatById(Integer.parseInt(str)).getUsername())
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(","));
            condition.setValue(receiverName);
            value=receiverName;
        }
        //对于机构条件特殊处理
        if (StringUtils.equals(fieldCode,"bank_org")){
            String[] splitBank = value.toString().split(",");
            for (int i=0;i<splitBank.length;i++){
                String[] splitAccount = splitBank[i].split("_");
                Integer accountId=Integer.valueOf(splitAccount[0]);
                Integer bankOrg=Integer.valueOf(splitAccount[1]);
                if (field.length()==0){
                    field=field+"(";
                }
                field=field+"(t1.account_id="+accountId+" and t1.bank_org="+bankOrg+")";
                if (i<splitBank.length-1){
                    field=field+" or ";
                }
                if (i==splitBank.length-1){
                    field=field+")";
                }
            }
            return field;
        }else if (StringUtils.equals(fieldCode,"org_code")){
            String[] splitBank = value.toString().split(",");
            StringBuilder result = new StringBuilder();
            field="t1.org_code in (";
            for (int i = 0; i < splitBank.length; i++) {
                String[] splitAccount = splitBank[i].split("_");
                if (splitAccount.length > 1) {
                    result.append(splitAccount[1]); // 拼接 _ 后面的数
                    if (i < splitBank.length - 1) {
                        result.append(","); // 添加逗号分隔符（除了最后一个元素）
                    }
                }
            }
            field=field+result.toString()+")";
            return field;
        }
        if (qcObject.equals(BusinessConstants.TaskConstants.AI_QC_Object)){
            ConditionEnum.AiQCObject enumByKey = ConditionEnum.AiQCObject.getEnumByKey(fieldCode);
            if (enumByKey != null){
                field = enumByKey.getDesc() + "." + condition.getFieldCode();
            }else {
                field = "t1." + condition.getFieldCode();
            }
        }else if (qcObject.equals(BusinessConstants.TaskConstants.MANUAL_QC_Object)){
            ConditionEnum.CrmQCObject enumByKey = ConditionEnum.CrmQCObject.getEnumByKey(fieldCode);
            if (enumByKey != null){
                field = enumByKey.getDesc() + "." + condition.getFieldCode();
            }else {
                field = "t1." + condition.getFieldCode();
            }
        }


        switch (operator) {
            case "equals":
                if (value != null) {
                    return field + " = '" + escapeValue(value) + "'";
                }
                break;

            case "not_equals":
                if (value != null) {
                    return field + " != '" + escapeValue(value) + "'";
                }
                break;

            case "contains":
                if (value != null && value.toString().trim().length() > 0) {
                    List<String> items = Arrays.stream(value.toString().split(","))
                            .map(String::trim)
                            .filter(item -> !item.isEmpty())
                            .collect(Collectors.toList());

                    if (!items.isEmpty()) {
                        String inValues = items.stream()
                                .map(this::escapeValue)
                                .map(v -> "'" + v + "'")
                                .collect(Collectors.joining(","));
                        return field + " IN (" + inValues + ")";
                    }
                }
                break;

            case "not_contains":
                if (value != null && value.toString().trim().length() > 0) {
                    List<String> items = Arrays.stream(value.toString().split(","))
                            .map(String::trim)
                            .filter(item -> !item.isEmpty())
                            .collect(Collectors.toList());

                    if (!items.isEmpty()) {
                        String inValues = items.stream()
                                .map(this::escapeValue)
                                .map(v -> "'" + v + "'")
                                .collect(Collectors.joining(","));
                        return "(" + field + " NOT IN (" + inValues + ") OR " + field + " IS NULL)";
                    }
                }
                break;

            case "greater_than":
                //&& ("NUMBER".equals(fieldType) || "DATE".equals(fieldType))
                if (value != null ) {
                    return field + " > '" + escapeValue(value) + "'";
                } else {
                    return "1 = 0";
                }

            case "less_than":
                //&& ("NUMBER".equals(fieldType) || "DATE".equals(fieldType))
                if (value != null) {
                    return field + " < '" + escapeValue(value) + "'";
                } else {
                    return "1 = 0";
                }
            case "range":
                if (value != null && value.toString().trim().length() > 0) {
                    String[] values = value.toString().split(",");
                    return field + " BETWEEN '" + escapeValue(values[0]) + "' AND '" + escapeValue(values[1]) + "'";
                }
            default:
                return "1 = 0";
        }

        return null;
    }

    /**
     * 简单的SQL注入防护：转义单引号
     */
    private String escapeValue(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString().replace("'", "''");
    }

    public List<AiDialCallTypeResponse> getAiDialType() {
        ConditionEnum.AiDialCallType[] values = ConditionEnum.AiDialCallType.values();
        List<AiDialCallTypeResponse> list = new ArrayList<>();
        for (ConditionEnum.AiDialCallType value : values) {
            AiDialCallTypeResponse aiDialCallTypeResponse = new AiDialCallTypeResponse().setId(value.getKey()).setName(value.getDesc());
            list.add(aiDialCallTypeResponse);
        }
        return list;
    }
}
