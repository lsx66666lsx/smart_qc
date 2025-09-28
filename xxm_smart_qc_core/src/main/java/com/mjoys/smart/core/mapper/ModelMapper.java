package com.mjoys.smart.core.mapper;

import com.mjoys.smart.core.entity.ModelEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author EDY
* @description 针对表【t_qc_model(质检模型表)】的数据库操作Mapper
* @createDate 2025-09-03 17:34:44
* @Entity com.mjoys.smart.core.entity.QcModelEntity
*/
public interface ModelMapper extends BaseMapper<ModelEntity> {

    ModelEntity getModelInfo(@Param("entity") ModelEntity modelEntity);
}




