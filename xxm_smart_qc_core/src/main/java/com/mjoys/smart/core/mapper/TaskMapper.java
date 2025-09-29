package com.mjoys.smart.core.mapper;

import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;


public interface TaskMapper extends BaseMapper<TaskEntity> {

    Boolean updateBatchTask(@Param("list") List<Integer> aiQcTaskIdAndQCStatus,
                            @Param("qcStatus") Integer qcStatus,
                            @Param("aiQcFinishTime") LocalDateTime aiQcFinishTime);

    Boolean updateTaskById(@Param("taskDTO") TaskDTO taskDTO);

    List<TaskEntity> getTaskInfo(@Param("taskDTO") TaskDTO taskDTO);
}




