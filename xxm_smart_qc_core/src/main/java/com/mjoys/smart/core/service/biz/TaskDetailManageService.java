package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.vo.TaskDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TaskDetailManageService {
    @Autowired
    private TaskDetailService taskDetailService;
    public List<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO) {
        List<TaskDetailVO> taskDetailVOList = taskDetailService.getTaskDetailList(taskDetailDTO);
        return taskDetailVOList;
    }

    public TaskDetailEntity getTaskDetailById(Long id) {
        return taskDetailService.getById(id);
    }

    public String getRecordFile(Long id) {
        return taskDetailService.getRecordFile(id);
    }

    public void delTaskDetailsByTaskId(Integer id) {
        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .eq(TaskDetailEntity::getTaskId, id);
        taskDetailService.remove(queryWrapper);
    }

    public String getRecordFileByResId(Integer resId) {
        return taskDetailService.getRecordFileByResId(resId);
    }

    public String getRecordFileByResIdFromLog(Integer resId) {
        return taskDetailService.getRecordFileByResIdFromLog(resId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveBatch(List<TaskDetailEntity> taskDetailList) {
        boolean success = taskDetailService.saveBatch(taskDetailList);
        return success;
    }


    public Map<Integer, Long> countByQcCrmStatus(List<Integer> taskIds) {
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.atStartOfDay();
        LocalDateTime endTime = today.atTime(23, 59, 59);

        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .select(TaskDetailEntity::getQcCrmStatus)
                .apply("COUNT(*) as count")
                .in(TaskDetailEntity::getTaskId, taskIds)
                .ge(TaskDetailEntity::getCreateTime, startTime)
                .le(TaskDetailEntity::getCreateTime, endTime)
                .groupBy(TaskDetailEntity::getQcCrmStatus);

        List<Map<String, Object>> results = taskDetailService.listMaps(queryWrapper);
        if(results == null || results.isEmpty()){
            return Collections.emptyMap();
        }
        // 处理结果转换为 Map<Integer, Long>
        Map<Integer, Long> resultMap = results.stream()
                .collect(Collectors.toMap(
                        map -> (Integer) map.get("qc_crm_status"),
                        map -> ((Number) map.get("count")).longValue()
                ));
        return resultMap;
    }

    public Map<Integer, Long> countQcCrmStatusByTaskId(int taskId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.atStartOfDay();
        LocalDateTime endTime = today.atTime(23, 59, 59);

        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .select(TaskDetailEntity::getQcCrmStatus)
                .apply("COUNT(*) as count")
                .eq(TaskDetailEntity::getTaskId, taskId)
                .ge(TaskDetailEntity::getCreateTime, startTime)
                .le(TaskDetailEntity::getCreateTime, endTime)
                .groupBy(TaskDetailEntity::getQcCrmStatus);
        List<Map<String, Object>> results = taskDetailService.listMaps(queryWrapper);
        if(results == null || results.isEmpty()){
            return Collections.emptyMap();
        }
        Map<Integer, Long> resultMap = results.stream()
                .collect(Collectors.toMap(
                        map -> (Integer) map.get("qc_crm_status"),
                        map -> ((Number) map.get("count")).longValue()
                ));
        return resultMap;
    }

    public Boolean updateBatchTaskDetail(Map<Integer, Long> map) {
        List<TaskDetailEntity> taskDetailList = map.entrySet().stream()
                .map(entry -> new TaskDetailEntity()
                        .setId(entry.getValue())
                        .setTaskId(entry.getKey())
                        .setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH))
                .collect(Collectors.toList());
        boolean success = taskDetailService.updateBatchById(taskDetailList);
        return success;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateBatchFailTaskDetail(Map<Integer, Long> map) {
        List<TaskDetailEntity> taskDetailList = map.entrySet().stream()
                .map(entry -> new TaskDetailEntity()
                        .setId(entry.getValue())
                        .setTaskId(entry.getKey())
                        .setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FAIL))
                .collect(Collectors.toList());
        taskDetailService.updateBatchById(taskDetailList);
    }
}
