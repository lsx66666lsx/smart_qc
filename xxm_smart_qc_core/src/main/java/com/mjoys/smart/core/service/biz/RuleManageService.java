package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mjoys.smart.core.dto.RuleDTO;
import com.mjoys.smart.core.entity.RuleEntity;
import com.mjoys.smart.core.service.db.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class RuleManageService{
    @Autowired
    private RuleService ruleService;
    public boolean isRuleCodeExist(RuleDTO ruleDTO) {
        LambdaQueryWrapper<RuleEntity> queryWrapper =new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getRuleCode, ruleDTO.getRuleCode())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .eq(RuleEntity::getIsDeleted, 0);
        return ruleService.exists(queryWrapper);

    }

    public Boolean isRuleNameExist(RuleDTO ruleDTO) {
        LambdaQueryWrapper<RuleEntity> queryWrapper = new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getRuleName, ruleDTO.getRuleName())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .eq(RuleEntity::getIsDeleted, 0);
        return ruleService.exists(queryWrapper);
    }

    public Boolean addRule(RuleDTO ruleDTO) {
        RuleEntity ruleENtity = new RuleEntity();
        BeanUtil.copyProperties(ruleDTO, ruleENtity);
        ruleENtity.setIsDeleted(0);
        //TODO ：获取当前用户信息
        ruleENtity.setCreatedBy("admin");
        ruleENtity.setCreateTime(LocalDateTime.now());
        ruleENtity.setUpdateBy("admin");
        ruleENtity.setUpdateTime(LocalDateTime.now());
        return ruleService.save(ruleENtity);
    }

    public boolean deleteRuleById(Integer id) {
        LambdaUpdateWrapper<RuleEntity> updateWrapper = new LambdaUpdateWrapper<RuleEntity>()
                .eq(RuleEntity::getId, id)
                .set(RuleEntity::getIsDeleted, id)
                //TODO ：获取当前用户信息
                .set(RuleEntity::getUpdateBy, "admin")
                .set(RuleEntity::getUpdateTime, LocalDateTime.now());

        return ruleService.update(updateWrapper);
    }

    public boolean isRuleExist(Integer id) {
        LambdaUpdateWrapper<RuleEntity> queryWrapper = new LambdaUpdateWrapper<RuleEntity>()
                .eq(RuleEntity::getId, id)
                .eq(RuleEntity::getIsDeleted, 0);
        return ruleService.exists(queryWrapper);
    }
}
