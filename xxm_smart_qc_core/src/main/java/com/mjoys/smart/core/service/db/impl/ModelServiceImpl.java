package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.ModelEntity;
import com.mjoys.smart.core.mapper.ModelMapper;
import com.mjoys.smart.core.service.db.ModelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
* @author EDY
* @description 针对表【t_qc_model(质检模型表)】的数据库操作Service实现
* @createDate 2025-09-03 17:34:44
*/
@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, ModelEntity>
    implements ModelService {

    @Resource
    private ModelMapper modelMapper;

    @Override
    public ModelEntity getModelInfo(ModelEntity modelEntity) {
        ModelEntity modelInfo = modelMapper.getModelInfo(modelEntity);
        if (modelInfo == null) {
            return new ModelEntity();
        }
        return modelInfo;
    }
}




