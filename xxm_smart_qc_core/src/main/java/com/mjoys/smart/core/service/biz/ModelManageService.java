package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mjoys.smart.core.dto.ModelDTO;
import com.mjoys.smart.core.entity.ModelEntity;
import com.mjoys.smart.core.service.db.ModelService;
import com.mjoys.smart.utils.NumberGeneratorUtil;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ModelManageService {
    @Autowired
    private ModelService modelService;
    @Autowired
    private NumberGeneratorUtil numberGeneratorUtil;

    public boolean isModelExists(String modelName) {
       /* QueryWrapper<ModelEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ModelEntity.getModelName(), modelName);
        return modelService.exists(queryWrapper);*/
        LambdaQueryWrapper<ModelEntity> queryWrapper = new QueryWrapper<ModelEntity>().lambda()
                .eq(modelName != null, ModelEntity::getModelName, modelName);
        return modelService.exists(queryWrapper);
    }

    public Boolean addModel(ModelDTO modelDTO) {
        try {
            ModelEntity modelEntity = new ModelEntity();
            BeanUtil.copyProperties(modelDTO, modelEntity);
            //生成模型编号
            String modelCode = numberGeneratorUtil.generateSingle("", "model");
            modelEntity.setModelCode(modelCode);

            //填充其它参数
            modelEntity.setIsDeleted(0);
            //TODO：获取当前用户信息
            modelEntity.setCreatedBy("admin");
            modelEntity.setCreateTime(LocalDateTime.now());
            modelEntity.setUpdateBy("admin");
            modelEntity.setUpdateTime(LocalDateTime.now());

            return modelService.save(modelEntity);
        } catch (Exception e) {
            // 记录具体异常信息
            e.printStackTrace();
            throw new RuntimeException("新增模型失败");
        }
    }
}
