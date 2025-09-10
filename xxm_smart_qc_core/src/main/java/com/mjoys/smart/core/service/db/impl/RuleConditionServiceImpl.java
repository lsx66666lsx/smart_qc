package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.TaskConditionEntity;
import com.mjoys.smart.core.mapper.TaskConditionMapper;
import com.mjoys.smart.core.service.db.TaskConditionService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class RuleConditionServiceImpl extends ServiceImpl<TaskConditionMapper, TaskConditionEntity>
    implements TaskConditionService {

    @Override
    public List<TaskConditionEntity> getConditionInfoByGroupId(Integer id) {
        List<TaskConditionEntity> list = this.list(new QueryWrapper<TaskConditionEntity>().eq("condition_group_id", id));
        if (list == null || list.size() == 0) {
            return List.of();
        }
        return list;
    }
}




