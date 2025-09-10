package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.TaskConditionGroupEntity;
import com.mjoys.smart.core.service.db.TaskConditionGroupService;
import com.mjoys.smart.core.mapper.TaskConditionGroupMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author EDY
* @description 针对表【t_qc_rule_condition_group(质检任务规则组表)】的数据库操作Service实现
* @createDate 2025-09-05 10:52:49
*/
@Service
public class RuleConditionGroupServiceImpl extends ServiceImpl<TaskConditionGroupMapper, TaskConditionGroupEntity>
    implements TaskConditionGroupService {

    @Override
    public List<TaskConditionGroupEntity> getConditionGroupInfoByTaskId(Integer taskId) {

        List<TaskConditionGroupEntity> list = this.list(new QueryWrapper<TaskConditionGroupEntity>().eq("task_id", taskId));
        if (list == null || list.size() == 0) {
            return List.of();
        }
        return list;
    }
}




