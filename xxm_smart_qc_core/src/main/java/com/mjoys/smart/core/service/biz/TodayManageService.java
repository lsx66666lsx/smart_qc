package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TodayManageService {
    @Autowired
    private TaskManageService taskManageService;
    @Autowired
    private TaskDetailManageService taskDetailManageService;
    public StatisticsVO getTodayStatistics(Long userId) {
        StatisticsVO statisticsVO = new StatisticsVO();

        List<TaskEntity> tasks = taskManageService.getTasksByUserId(userId);
        if(tasks == null){
            tasks = Collections.emptyList();
        }
        Map<Integer, Long> qcTypeCountMap = tasks.stream().collect(Collectors.groupingBy(TaskEntity::getQcType, Collectors.counting()));

        Long aiQcTaskCount = qcTypeCountMap.getOrDefault(0, 0L);
        Long manualQcTaskCount = qcTypeCountMap.getOrDefault(1, 0L);

        statisticsVO.setAiQcTaskCount(aiQcTaskCount.intValue());
        statisticsVO.setManualQcTaskCount(manualQcTaskCount.intValue());
        statisticsVO.setMyQcTaskCount(tasks.size());

        if(!tasks.isEmpty()){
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
        } else {
            setDefaultValues(statisticsVO);
        }
        return statisticsVO;
    }
    private void setDefaultValues(StatisticsVO statisticsVO) {
        statisticsVO.setQcCompletionRate(0.0);
        statisticsVO.setTodayQcedCallCount(0);
        statisticsVO.setRemainQcCallCount(0);
    }
}
