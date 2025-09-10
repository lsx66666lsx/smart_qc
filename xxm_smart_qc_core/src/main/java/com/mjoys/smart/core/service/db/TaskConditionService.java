package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.entity.TaskConditionEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface TaskConditionService extends IService<TaskConditionEntity> {

    List<TaskConditionEntity> getConditionInfoByGroupId(Integer id);
}
