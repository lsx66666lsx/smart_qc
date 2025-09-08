package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.EnumConstants;
import com.mjoys.smart.core.entity.FieldMetadataEntity;
import com.mjoys.smart.core.service.db.FieldMetadataService;
import com.mjoys.smart.core.vo.FieldMetadataVO;
import com.mjoys.smart.core.vo.OperatorsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ManageService {
    @Autowired
    private FieldMetadataService fieldMetadataService;

    /**
     * 查询所有条件字段信息
     * @return
     */
    public List<FieldMetadataVO> getFileMetadata() {
        LambdaQueryWrapper<FieldMetadataEntity> queryWrapper = new LambdaQueryWrapper<FieldMetadataEntity>()
                .select(FieldMetadataEntity::getId, FieldMetadataEntity::getFieldCode, FieldMetadataEntity::getFieldLabelCn,FieldMetadataEntity::getAllowedOperators, FieldMetadataEntity::getDescription);

        return fieldMetadataService.list(queryWrapper).stream().map(FieldMetadata -> {
            FieldMetadataVO fieldMetadataVO = new FieldMetadataVO();
            BeanUtil.copyProperties(FieldMetadata, fieldMetadataVO);
            return fieldMetadataVO;
        }).toList();
    }

    public List<OperatorsResponse> getOperatorList() {
        EnumConstants.Operator operators[] = EnumConstants.Operator.values();
        List<OperatorsResponse> operatorList = new ArrayList<>();
        for (EnumConstants.Operator operator : operators) {
            OperatorsResponse operatorsResponse = new OperatorsResponse();
            operatorsResponse.setCode(operator.getCode());
            operatorsResponse.setLabel(operator.getLabel());
            operatorList.add(operatorsResponse);
        }
        return operatorList;
    }
}
