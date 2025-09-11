package com.mjoys.smart.core.service.biz;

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
    public StatisticsVO getTodayStatistics(Long userId) {
        StatisticsVO statisticsVO = new StatisticsVO();

        List<TaskEntity> tasks = Optional.ofNullable(taskManageService.getTasksByUserId(userId))
                .orElse(Collections.emptyList());


        if(!tasks.isEmpty()){
            Map<Integer, Long> qcTypeCountMap = tasks.stream()
                    .collect(Collectors.groupingBy(TaskEntity::getQcType, Collectors.counting()));

            statisticsVO.setAiQcTaskCount(qcTypeCountMap.getOrDefault(0, 0L).intValue());
            statisticsVO.setManualQcTaskCount(qcTypeCountMap.getOrDefault(1, 0L).intValue());
            statisticsVO.setMyQcTaskCount(tasks.size());

            List<Integer> taskIds = tasks.stream().map(TaskEntity::getId).collect(Collectors.toList());
            Map<Integer, Long> crmStatusMap = taskDetailManageService.countByQcCrmStatus(taskIds);
            if(crmStatusMap == null){
                crmStatusMap = Collections.emptyMap();
            }
            Long todayQcedCallCount = crmStatusMap.getOrDefault(1, 0L);
            Long remainQcCallCount = crmStatusMap.getOrDefault(0, 0L);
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


    public List<TodoVO> getTodoList(TodayQueryDTO todayQueryDTO, Long userId) {

        List<TaskEntity> tasks = Optional.ofNullable(taskManageService.getTasksByUserIdAndQcType(userId, todayQueryDTO)).orElse(Collections.emptyList());
        if(!tasks.isEmpty()) {
            return tasks.stream().map(task -> {
                TodoVO todoVO = new TodoVO();
                int taskId = task.getId();
                Map<Integer, Long> qcCrmStatusMap = taskDetailManageService.countQcCrmStatusByTaskId(taskId);
                if (qcCrmStatusMap == null) {
                    qcCrmStatusMap = Collections.emptyMap();
                }
                Long remainCallCount = qcCrmStatusMap.getOrDefault(0, 0L);
                todoVO.setRemainCallCount(remainCallCount.intValue());
                Long callTotalCount = qcCrmStatusMap.getOrDefault(1, 0L) + remainCallCount;
                todoVO.setCallTotalCount(callTotalCount.intValue());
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
