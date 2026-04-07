package com.mjoys.smart.core.service.db;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mjoys.smart.core.entity.TaskContentKeywordEntity;

import java.util.List;

public interface TaskContentKeywordService extends IService<TaskContentKeywordEntity> {

    List<TaskContentKeywordEntity> listByTaskDetailId(Long taskDetailId);
}
