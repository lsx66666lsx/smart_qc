package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.entity.TaskConditionGroupEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface TaskConditionGroupService extends IService<TaskConditionGroupEntity> {

    List<TaskConditionGroupEntity> getConditionGroupInfoByTaskId(Integer taskId);
}
