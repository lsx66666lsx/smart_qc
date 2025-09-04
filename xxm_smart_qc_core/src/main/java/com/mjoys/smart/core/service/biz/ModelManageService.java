package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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

    /**
     * 根据模型名称判断模型是否存在
     * @param modelDTO
     * @return
     */
    public boolean isModelExists(ModelDTO modelDTO) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new QueryWrapper<ModelEntity>().lambda()
                .eq(modelDTO.getModelName() != null, ModelEntity::getModelName, modelDTO.getModelName())
                .eq(ModelEntity::getIsDeleted, 0)
                .ne(modelDTO.getId() != null, ModelEntity::getId, modelDTO.getId());

        return modelService.exists(queryWrapper);
    }

    /*
     * 添加模型
     * @param modelDTO
     * @return
     */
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
            throw new RuntimeException("新增模型失败");
        }
    }

    /**
     * 根据id删除模型
     * @param id
     * @return
     */
    public boolean deleteModelById(Integer id) {
        try {
            modelService.removeById(id);
            return true;
        } catch (Exception e) {
            // 记录具体异常信息
            throw new RuntimeException("删除模型失败");
        }
    }

    public ModelEntity getModelById(Integer id) {
        return modelService.getById(id);
    }

    public boolean updateModelById(ModelDTO modelDTO) {
        try {
            ModelEntity modelEntity = new ModelEntity();
            BeanUtil.copyProperties(modelDTO, modelEntity);
            //TODO ：获取当前用户信息
            modelEntity.setUpdateBy("admin");
            modelEntity.setUpdateTime(LocalDateTime.now());
            return modelService.updateById(modelEntity);
        } catch (Exception e) {
            // 记录具体异常信息
            throw new RuntimeException("更新模型失败");
        }
    }
}
