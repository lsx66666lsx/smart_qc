package com.mjoys.smart.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RecordAnalyMapper extends BaseMapper<RecordAnalyEntity> {
    RecordAnalyEntity getRecordAnaly(@Param("entity") RecordAnalyEntity recordAnalyEntity);
}
