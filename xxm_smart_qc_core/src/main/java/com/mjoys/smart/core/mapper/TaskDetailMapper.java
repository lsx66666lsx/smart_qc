package com.mjoys.smart.core.mapper;

import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


public interface TaskDetailMapper extends BaseMapper<TaskDetailEntity> {

    @MapKey("qc_crm_status")
    List<Map<String, Object>> listMapsByTaskIds(@Param("taskIds") List<Integer> taskIds, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @MapKey("qc_ai_status")
    List<Map<String, Object>> countQcAiStatusByTaskId(@Param("taskId") Integer taskId);

    @MapKey("qc_crm_status")
    List<Map<String, Object>> countQcCrmStatusByTaskId(@Param("taskId") Integer taskId);
}




