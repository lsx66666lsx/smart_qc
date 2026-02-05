package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.ModelDTO;
import com.mjoys.smart.core.entity.ModelEntity;
import com.mjoys.smart.core.service.db.ModelService;
import com.mjoys.smart.core.vo.ModelIdAndNameVO;
import com.mjoys.smart.core.vo.ModelVO;
import com.mjoys.smart.core.vo.RuleVO;
import com.mjoys.uac.common.pojo.PreUacUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ModelManageService {
    @Autowired
    private ModelService modelService;
    @Autowired
    private RuleManageService ruleManageService;
    /**
     * 根据模型名称判断模型是否存在
     * @param modelDTO
     * @return
     */
    public boolean isModelNameExists(ModelDTO modelDTO) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<ModelEntity>()
                .eq(modelDTO.getModelName() != null, ModelEntity::getModelName, modelDTO.getModelName())
                .eq(ModelEntity::getIsDeleted, BusinessConstants.ModelConstants.MODEL_ENABLE_STATUS)
                .ne(modelDTO.getId() != null, ModelEntity::getId, modelDTO.getId());

        return modelService.exists(queryWrapper);
    }

    /*
     * 添加模型
     * @param modelDTO
     * @return
     */
    public boolean addModel(ModelDTO modelDTO) {
        try {
            ModelEntity modelEntity = new ModelEntity();
            BeanUtil.copyProperties(modelDTO, modelEntity);
            //填充其它参数
            modelEntity.setIsDeleted(BusinessConstants.ModelConstants.MODEL_ENABLE_STATUS);
            modelEntity.setCreatedBy(modelDTO.getCreatedBy());
            modelEntity.setCreateTime(LocalDateTime.now());
            modelEntity.setUpdateBy(modelDTO.getUpdateBy());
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
    public boolean deleteModelById(Integer id, PreUacUser  user) {
        try {
            LambdaUpdateWrapper<ModelEntity> updateWrapper = new LambdaUpdateWrapper<ModelEntity>()
                    .eq(ModelEntity::getId, id)
                    .set(ModelEntity::getIsDeleted, id)
                    .set(ModelEntity::getUpdateBy, user.getUser())
                    .set(ModelEntity::getUpdateTime, LocalDateTime.now());
            return modelService.update(updateWrapper);
        } catch (Exception e) {
            // 记录具体异常信息
            throw new RuntimeException("删除模型失败");
        }
    }

    /**
     * 根据id查询模型
     * @param id
     * @return
     */
    public boolean getModelById(Integer id) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<ModelEntity>()
                .eq(ModelEntity::getId, id)
                .eq(ModelEntity::getIsDeleted, BusinessConstants.ModelConstants.MODEL_ENABLE_STATUS);
        return modelService.exists(queryWrapper);
    }

    public boolean updateModel(ModelDTO modelDTO, PreUacUser user) {
        try {
            LambdaUpdateWrapper<ModelEntity> updateWrapper = new LambdaUpdateWrapper<ModelEntity>()
                    .eq(ModelEntity::getId, modelDTO.getId())
                    .eq(ModelEntity::getIsDeleted, BusinessConstants.ModelConstants.MODEL_ENABLE_STATUS)
                    .set(ModelEntity::getModelName, modelDTO.getModelName())
                    .set(ModelEntity::getModelDesc, modelDTO.getModelDesc())
                    .set(ModelEntity::getModelType, modelDTO.getModelType())
                    .set(ModelEntity::getUpdateBy, user)
                    .set(ModelEntity::getUpdateTime, LocalDateTime.now())
                    .set(modelDTO.getApiKey() != null, ModelEntity::getApiKey, modelDTO.getApiKey())
                    .set(modelDTO.getApiKey() == null, ModelEntity::getApiKey, null);
            return modelService.update(updateWrapper);
        } catch (Exception e) {
            // 记录具体异常信息
            throw new RuntimeException("更新模型失败");
        }
    }

    /**
     * 查询所有模型
     * @return
     */
    public List<ModelVO> getModels() {
        List<ModelEntity> modelEntities = modelService.list(new LambdaQueryWrapper<ModelEntity>()
                .eq(ModelEntity::getIsDeleted, BusinessConstants.ModelConstants.MODEL_ENABLE_STATUS));
        List<ModelVO> modelVOList = modelEntities.stream().map(modelEntity -> {
            ModelVO modelVO = new ModelVO();
            BeanUtil.copyProperties(modelEntity, modelVO);
            List<RuleVO> rulesByModelId = ruleManageService.getRulesByModelId(modelEntity.getId());
            modelVO.setHasRule(rulesByModelId.isEmpty() ? 0 : 1);
            return modelVO;
        }).toList();
        return modelVOList;
    }
    /**
     * 查询所有模型id和名称
     * @return
     */

    public List<ModelIdAndNameVO> getModelIdAndName(Integer modelType) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<ModelEntity>()
                .select(ModelEntity::getId, ModelEntity::getModelName)
                .eq(ModelEntity::getModelType, modelType)
                .eq(ModelEntity::getIsDeleted, BusinessConstants.ModelConstants.MODEL_ENABLE_STATUS);
        List<ModelIdAndNameVO> modelIdAndNameVOList = modelService.list(queryWrapper).stream().map(modelEntity -> {
            ModelIdAndNameVO modelIdAndNameVO = new ModelIdAndNameVO();
            modelIdAndNameVO.setId(modelEntity.getId());
            modelIdAndNameVO.setModelName(modelEntity.getModelName());
            return modelIdAndNameVO;
        }).toList();
        return modelIdAndNameVOList;
    }

    public String getModelNameById(Integer modelId) {
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<ModelEntity>()
                .eq(ModelEntity::getId, modelId)
                .select(ModelEntity::getModelName);
        ModelEntity entity = modelService.getOne(queryWrapper);
        return entity == null ? "" : entity.getModelName();
    }

    public ModelEntity getModelInfo(ModelEntity modelEntity) {
        ModelEntity modelInfo=modelService.getModelInfo(modelEntity);
        return modelInfo;
    }
}
