package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.TodayQueryDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.vo.StatisticsVO;
import com.mjoys.smart.core.vo.TodoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TodayManageService {
    @Autowired
    private TaskManageService taskManageService;
    @Autowired
    private TaskDetailManageService taskDetailManageService;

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

            // 获取任务详情中的CRM状态统计信息
            List<Integer> taskIds = tasks.stream().map(TaskEntity::getId).collect(Collectors.toList());
            Map<Integer, Long> crmStatusMap = taskDetailManageService.countByQcCrmStatus(taskIds);
            if(crmStatusMap == null){
                crmStatusMap = Collections.emptyMap();
            }
            // 计算质检完成率
            Long todayQcedCallCount = crmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);
            Long remainQcCallCount = crmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L);
            double total = todayQcedCallCount.doubleValue() + remainQcCallCount.doubleValue();
            if(total > 0){
                statisticsVO.setQcCompletionRate(todayQcedCallCount.doubleValue() / total);
            } else {
                statisticsVO.setQcCompletionRate(0.0);
            }
            statisticsVO.setTodayQcedCallCount(todayQcedCallCount.intValue());
            statisticsVO.setRemainQcCallCount(remainQcCallCount.intValue());
        }
        return statisticsVO;
    }


    /**
     * 根据用户ID和查询条件获取任务列表，并转换为待办事项VO列表
     * @param userId 用户ID
     * @param todayQueryDTO 今日查询条件DTO
     * @return 待办事项VO列表，包含任务信息和质检相关统计
     */
    public List<TodoVO> getTodoList(TodayQueryDTO todayQueryDTO, Integer userId) {

        List<TaskEntity> tasks = Optional.ofNullable(taskManageService.getTasksByUserIdAndQcType(userId, todayQueryDTO)).orElse(Collections.emptyList());
        if(!tasks.isEmpty()) {
            return tasks.stream().map(task -> {
                TodoVO todoVO = new TodoVO();
                int taskId = task.getId();
                // 获取任务下各质检状态的CRM数量统计
                Map<Integer, Long> qcCrmStatusMap = taskDetailManageService.countQcCrmStatusByTaskId(taskId);
                if (qcCrmStatusMap == null) {
                    qcCrmStatusMap = Collections.emptyMap();
                }
                // 计算待质检通话数量和总通话数量
                Long remainCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L);
                todoVO.setRemainCallCount(remainCallCount.intValue());
                Long callTotalCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L) + remainCallCount;
                todoVO.setCallTotalCount(callTotalCount.intValue());
                // 计算质检率
                if (callTotalCount > 0) {
                    todoVO.setQcRate(remainCallCount.doubleValue() /callTotalCount.doubleValue());
                } else {
                    todoVO.setQcRate(0.0);
                }
                todoVO.setId(taskId);
                todoVO.setTaskName(task.getTaskName());
                todoVO.setQcType(task.getQcType());
                todoVO.setQcStatus(task.getQcStatus());
                return todoVO;
            }).toList();
        } else {
            return Collections.emptyList();
        }
    }

}
