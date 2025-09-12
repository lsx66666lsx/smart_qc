package com.mjoys.smart.core.service.db;

import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mjoys.smart.core.vo.TaskDetailVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


public interface TaskDetailService extends IService<TaskDetailEntity> {

    List<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO);

    String getRecordFile(Long id);

    String  getRecordFileByResId(Integer resId);

    String getRecordFileByResIdFromLog(Integer resId);

    List<Map<String, Object>> listMapsByTaskIds( List<Integer> taskIds, LocalDateTime startTime, LocalDateTime endTime);

    Integer countByTaskId(Integer taskId);

    List<Map<String, Object>> countByQcAiStatus(Integer taskId);

    List<TaskDetailEntity> getTaskDetailByQCStatus(Integer taskId,Integer qcAiStatus);
}
