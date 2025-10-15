package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.TodayQueryDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.ModelService;
import com.mjoys.smart.core.vo.StatisticsVO;
import com.mjoys.smart.core.vo.TodoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TodayManageService {
    @Autowired
    private TaskManageService taskManageService;
    @Autowired
    private TaskDetailManageService taskDetailManageService;
    @Autowired
    private ModelService modelService;

    /**
     * 获取用户今日统计信息
     * @param userId 用户ID
     * @return StatisticsVO 统计信息对象，包含AI质检任务数、人工质检任务数、我的质检任务总数、
     *         质检完成率、今日已质检通话数、剩余质检通话数等信息
     */
    public StatisticsVO getTodayStatistics(Integer userId) {
        StatisticsVO statisticsVO = new StatisticsVO();

        // 获取用户的所有任务列表
        List<TaskEntity> tasks = Optional.ofNullable(taskManageService.getTasksByUserId(userId))
                .orElse(Collections.emptyList());

        if(!tasks.isEmpty()){
            // 按质检类型分组统计任务数量
            Map<Integer, Long> qcTypeCountMap = tasks.stream()
                    .collect(Collectors.groupingBy(TaskEntity::getQcType, Collectors.counting()));

            statisticsVO.setAiQcTaskCount(qcTypeCountMap.getOrDefault(BusinessConstants.TaskConstants.AI_QC_Object, 0L).intValue());
            statisticsVO.setManualQcTaskCount(qcTypeCountMap.getOrDefault(BusinessConstants.TaskConstants.MANUAL_QC_Object, 0L).intValue());
            statisticsVO.setMyQcTaskCount(tasks.size());

            List<Integer> taskIds = tasks.stream().map(TaskEntity::getId).collect(Collectors.toList());

            //统计今日已质检通话
            LocalDate today = LocalDate.now();
            LocalDateTime startTime = today.atStartOfDay();
            LocalDateTime endTime = today.plusDays(1).atStartOfDay();
            Long todayQcedCallCount =taskDetailManageService.countByQcCrmStatus(taskIds, startTime, endTime).getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);

            //获取任务详情中的CRM状态统计信息
            Map<Integer, Long> crmStatusMap = taskDetailManageService.countByQcCrmStatus(taskIds, null, null);
            if(crmStatusMap == null){
                crmStatusMap = Collections.emptyMap();
            }
            // 计算质检完成率
            Long QcedCallCount = crmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);
            Long remainQcCallCount = crmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L);
            double total = QcedCallCount.doubleValue() + remainQcCallCount.doubleValue();

            TaskEntity taskEntity = tasks.get(0);
            statisticsVO.setModelId(taskEntity.getModelId());
            statisticsVO.setModelName(modelService.getById(taskEntity.getModelId()).getModelName());
            statisticsVO.setQcObject(taskEntity.getQcObject());
            statisticsVO.setTodayQcedCallCount(todayQcedCallCount.intValue());
            statisticsVO.setQcedCallCount(QcedCallCount.intValue());
            statisticsVO.setRemainQcCallCount(remainQcCallCount.intValue());

            if(total > 0){
                // 转换为百分比，四舍五入保留两位小数
                BigDecimal percentage = new BigDecimal((QcedCallCount.doubleValue() / total) * 100);
                statisticsVO.setQcCompletionRate(percentage.setScale(2, RoundingMode.HALF_UP).doubleValue());
            } else {
                statisticsVO.setQcCompletionRate(0.0);
            }

        }
        return statisticsVO;
    }


    /**
     * 根据用户ID和查询条件获取任务列表，并转换为待办事项VO列表
     * @param userId 用户ID
     * @param todayQueryDTO 今日查询条件DTO
     * @return 待办事项VO列表，包含任务信息和质检相关统计
     */
    public Page<TodoVO> getTodoList(TodayQueryDTO todayQueryDTO, Integer userId) {
        Page<TaskEntity> page = taskManageService.getTasksByUserIdAndQcObject(userId, todayQueryDTO);

        List<TaskEntity> tasks = Optional.ofNullable(page.getRecords()).orElse(Collections.emptyList());
        if(!tasks.isEmpty()) {
            List<TodoVO> list = tasks.stream().map(task -> {
                TodoVO todoVO = new TodoVO();
                int taskId = task.getId();
                // 获取任务下各质检状态的CRM数量统计
                Map<Integer, Long> qcCrmStatusMap = taskDetailManageService.countQcCrmStatusByTaskId(taskId);
                if (qcCrmStatusMap == null) {
                    qcCrmStatusMap = Collections.emptyMap();
                }
                // 计算待质检通话数量和总通话数量
                Long remainCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L);
                Long qcedCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);
                Long callTotalCount = qcedCallCount + remainCallCount;

                todoVO.setModelName(modelService.getById(task.getModelId()).getModelName());
                todoVO.setModelId(task.getModelId());
                todoVO.setQcObject(task.getQcObject());
                todoVO.setRemainCallCount(remainCallCount.intValue());
                todoVO.setQcedCallCount(qcedCallCount.intValue());
                todoVO.setCallTotalCount(callTotalCount.intValue());
                // 计算质检率
                if (callTotalCount > 0) {
                    BigDecimal percentage = new BigDecimal((qcedCallCount.doubleValue() / callTotalCount.doubleValue()) * 100);
                    // 转换为百分比，四舍五入保留两位小数
                    todoVO.setQcRate(percentage.setScale(2, RoundingMode.HALF_UP).doubleValue());
                } else {
                    todoVO.setQcRate(0.0);
                }
                todoVO.setId(taskId);
                todoVO.setTaskName(task.getTaskName());
                todoVO.setQcType(task.getQcType());
                todoVO.setCrmQcStatus(task.getCrmQcStatus());
                if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)) {
                    todoVO.setAiQcStatus(task.getAiQcStatus());
                }
                return todoVO;
            }).toList();
            Page<TodoVO> pageVO = new Page<>();
            pageVO.setRecords(list);
            pageVO.setTotal(page.getTotal());
            return pageVO;
        } else {
            return new Page<>();
        }
    }

}
