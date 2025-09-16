package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.RuleDTO;
import com.mjoys.smart.core.entity.RuleEntity;
import com.mjoys.smart.core.service.db.RuleService;
import com.mjoys.smart.core.vo.RuleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RuleManageService{
    @Autowired
    private RuleService ruleService;

    /**
     * 判断规则编号是否存在
     * @param ruleDTO
     * @return
     */
    public boolean isRuleCodeExist(RuleDTO ruleDTO) {
        LambdaQueryWrapper<RuleEntity> queryWrapper =new LambdaQueryWrapper<RuleEntity>()
                .ne(ruleDTO.getId() == null, RuleEntity::getId, ruleDTO.getId())
                .eq(RuleEntity::getRuleCode, ruleDTO.getRuleCode())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .eq(RuleEntity::getIsDeleted, BusinessConstants.RuleConstants.RULE_ENABLE_STATUS);
        return ruleService.exists(queryWrapper);

    }

    /**
     * 判断规则名称是否存在
     * @param ruleDTO
     * @return
     */
    public boolean isRuleNameExist(RuleDTO ruleDTO) {
        LambdaQueryWrapper<RuleEntity> queryWrapper = new LambdaQueryWrapper<RuleEntity>()
                .ne(ruleDTO.getId() == null, RuleEntity::getId, ruleDTO.getId())
                .eq(RuleEntity::getRuleName, ruleDTO.getRuleName())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .eq(RuleEntity::getIsDeleted, BusinessConstants.RuleConstants.RULE_ENABLE_STATUS);
        return ruleService.exists(queryWrapper);
    }

    /**
     * 添加质检规则
     * @param ruleDTO
     * @return
     */
    public boolean addRule(RuleDTO ruleDTO) {
        RuleEntity ruleEntity = new RuleEntity();
        BeanUtil.copyProperties(ruleDTO, ruleEntity);
        ruleEntity.setIsDeleted(BusinessConstants.RuleConstants.RULE_ENABLE_STATUS);
        //TODO ：获取当前用户信息
        ruleEntity.setCreatedBy("admin");
        ruleEntity.setCreateTime(LocalDateTime.now());
        ruleEntity.setUpdateBy("admin");
        ruleEntity.setUpdateTime(LocalDateTime.now());
        return ruleService.save(ruleEntity);
    }

    /**
     * 根据ID删除质检规则
     * @param id
     * @return
     */
    public boolean deleteRuleById(Integer id) {
        LambdaUpdateWrapper<RuleEntity> updateWrapper = new LambdaUpdateWrapper<RuleEntity>()
                .eq(RuleEntity::getId, id)
                .set(RuleEntity::getIsDeleted, id)
                //TODO ：获取当前用户信息
                .set(RuleEntity::getUpdateBy, "admin")
                .set(RuleEntity::getUpdateTime, LocalDateTime.now());

        return ruleService.update(updateWrapper);
    }

    /**
     * 根据id判断规则是否存在
     * @param id
     * @return
     */
    public boolean isRuleExist(Integer id) {
        LambdaUpdateWrapper<RuleEntity> queryWrapper = new LambdaUpdateWrapper<RuleEntity>()
                .eq(RuleEntity::getId, id)
                .eq(RuleEntity::getIsDeleted, BusinessConstants.RuleConstants.RULE_ENABLE_STATUS);
        return ruleService.exists(queryWrapper);
    }

    /**
     * 修改质检规则
     * @param ruleDTO
     * @return
     */
    public boolean updateRule(RuleDTO ruleDTO) {
        LambdaUpdateWrapper<RuleEntity> updateWrapper = new LambdaUpdateWrapper<RuleEntity>()
                .eq(RuleEntity::getId, ruleDTO.getId())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .set(RuleEntity::getRuleCode, ruleDTO.getRuleCode())
                .set(RuleEntity::getRuleName, ruleDTO.getRuleName())
                .set(RuleEntity::getRuleDesc, ruleDTO.getRuleDesc())
                .set(!ruleDTO.getRuleTags().isBlank(),RuleEntity::getRuleTags, ruleDTO.getRuleTags())
                //TODO ：获取当前用户信息
                .set(RuleEntity::getUpdateBy, "admin")
                .set(RuleEntity::getUpdateTime, LocalDateTime.now());
        return ruleService.update(updateWrapper);
    }

    /**
     * 根据模型ID获取规则列表
     * @param modelId
     * @return
     */
    public List<RuleVO> getRulesByModelId(Integer modelId) {
        List<RuleEntity> list = ruleService.list(new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getModelId, modelId)
                .eq(RuleEntity::getIsDeleted, BusinessConstants.RuleConstants.RULE_ENABLE_STATUS));
        return list.stream().map(ruleEntity -> {
            RuleVO ruleVO = new RuleVO();
            BeanUtil.copyProperties(ruleEntity, ruleVO);
            return ruleVO;
        }).toList();
    }

    public RuleEntity getRuleByCode(String ruleCode) {
        return ruleService.getOne(new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getRuleCode, ruleCode)
                .eq(RuleEntity::getIsDeleted, BusinessConstants.RuleConstants.RULE_ENABLE_STATUS));
    }
}
