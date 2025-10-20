package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;


public interface TaskService extends IService<TaskEntity> {

    List<TaskEntity> getAdditionalTask(Integer qcObject);

    Boolean updateBatchTask(List<Integer> aiQcTaskIdAndQCStatus, Integer qcStatus, LocalDateTime finishTime);

    Boolean updateTaskById(TaskDTO taskDTO);

    List<TaskEntity> getTaskInfo(TaskDTO taskDTO);

    List<TaskEntity> getTaskByTaskIdList(List<Integer> taskIds);
}
