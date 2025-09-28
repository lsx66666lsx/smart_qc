package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.entity.ModelEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author EDY
* @description 针对表【t_qc_model(质检模型表)】的数据库操作Service
* @createDate 2025-09-03 17:34:44
*/
public interface ModelService extends IService<ModelEntity> {

    ModelEntity getModelInfo(ModelEntity modelEntity);
}
