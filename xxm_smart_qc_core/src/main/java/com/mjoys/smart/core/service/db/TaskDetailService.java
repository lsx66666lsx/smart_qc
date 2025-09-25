package com.mjoys.smart.core.service.db;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mjoys.smart.core.vo.TaskDetailVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


public interface TaskDetailService extends IService<TaskDetailEntity> {

    Page<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO);


    List<Map<String, Object>> listMapsByTaskIds( List<Integer> taskIds, LocalDateTime startTime, LocalDateTime endTime);

    Integer countByTaskId(Integer taskId);

    List<Map<String, Object>> countQcAiStatusByTaskId(Integer taskId);

    List<TaskDetailEntity> getTaskDetailByQCStatus(Integer taskId,Integer qcAiStatus);

    List<TaskDetailEntity> getTaskCrmByQCStatus(Integer taskId,Integer qcCrmStatus);

    List<Map<String, Object>> countQcCrmStatusByTaskId(Integer taskId);
}
