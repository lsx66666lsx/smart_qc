package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.entity.TaskContentKeywordEntity;
import com.mjoys.smart.core.mapper.TaskContentKeywordMapper;
import com.mjoys.smart.core.service.db.TaskContentKeywordService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Service
public class TaskContentKeywordServiceImpl extends ServiceImpl<TaskContentKeywordMapper, TaskContentKeywordEntity>
        implements TaskContentKeywordService {

    @Override
    public boolean removeByTaskDetailIds(Collection<Long> taskDetailIds) {
        if (taskDetailIds == null || taskDetailIds.isEmpty()) {
            return true;
        }
        return remove(new LambdaQueryWrapper<TaskContentKeywordEntity>()
                .in(TaskContentKeywordEntity::getTaskDetailId, taskDetailIds));
    }

    @Override
    public List<TaskContentKeywordEntity> listByTaskDetailId(Long taskDetailId) {
        if (taskDetailId == null) {
            return Collections.emptyList();
        }
        return list(new LambdaQueryWrapper<TaskContentKeywordEntity>()
                .eq(TaskContentKeywordEntity::getTaskDetailId, taskDetailId)
                .orderByAsc(TaskContentKeywordEntity::getSentenceIndex)
                .orderByAsc(TaskContentKeywordEntity::getId));
    }
}
