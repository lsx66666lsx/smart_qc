package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
    public boolean isRuleCodeExist(RuleDTO ruleDTO) {
        LambdaQueryWrapper<RuleEntity> queryWrapper =new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getRuleCode, ruleDTO.getRuleCode())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .eq(RuleEntity::getIsDeleted, 0);
        return ruleService.exists(queryWrapper);

    }

    public boolean isRuleNameExist(RuleDTO ruleDTO) {
        LambdaQueryWrapper<RuleEntity> queryWrapper = new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getRuleName, ruleDTO.getRuleName())
                .eq(RuleEntity::getModelId, ruleDTO.getModelId())
                .eq(RuleEntity::getIsDeleted, 0);
        return ruleService.exists(queryWrapper);
    }

    public boolean addRule(RuleDTO ruleDTO) {
        RuleEntity ruleEntity = new RuleEntity();
        BeanUtil.copyProperties(ruleDTO, ruleEntity);
        ruleEntity.setIsDeleted(0);
        //TODO ：获取当前用户信息
        ruleEntity.setCreatedBy("admin");
        ruleEntity.setCreateTime(LocalDateTime.now());
        ruleEntity.setUpdateBy("admin");
        ruleEntity.setUpdateTime(LocalDateTime.now());
        return ruleService.save(ruleEntity);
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

    public List<RuleVO> getRulesByModelId(Integer modelId) {
        List<RuleEntity> list = ruleService.list(new LambdaQueryWrapper<RuleEntity>()
                .eq(RuleEntity::getModelId, modelId)
                .eq(RuleEntity::getIsDeleted, 0));
        return list.stream().map(ruleEntity -> {
            RuleVO ruleVO = new RuleVO();
            BeanUtil.copyProperties(ruleEntity, ruleVO);
            return ruleVO;
        }).toList();
    }
}
