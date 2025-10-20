package com.mjoys.smart.core.service.db.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.mapper.TaskMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, TaskEntity>
    implements TaskService {

    @Resource
    private TaskMapper taskMapper;
    @Override
    public List<TaskEntity> getAdditionalTask(Integer qcObject) {
        QueryWrapper<TaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("qc_object", qcObject);
        queryWrapper.eq("is_additional", 1);
        return this.list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBatchTask(List<Integer> aiQcTaskIdAndQCStatus, Integer qcStatus, LocalDateTime aiQcFinishTime) {
        Boolean saveBatch =taskMapper.updateBatchTask(aiQcTaskIdAndQCStatus, qcStatus, aiQcFinishTime);
        return saveBatch;
    }

    @Override
    public Boolean updateTaskById(TaskDTO taskDTO) {
        return taskMapper.updateTaskById(taskDTO);
    }

    @Override
    public List<TaskEntity> getTaskInfo(TaskDTO taskDTO) {
        List<TaskEntity> taskInfoList =taskMapper.getTaskInfo(taskDTO);
        if (taskInfoList == null && taskInfoList.size() == 0){
            return List.of();
        }
        return taskInfoList;
    }
    @Override
    public List<TaskEntity> getTaskByTaskIdList(List<Integer> taskIds) {
        QueryWrapper<TaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", taskIds);
        return this.list(queryWrapper);
    }
}




