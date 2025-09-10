package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.biz.TodayManageService;
import com.mjoys.smart.core.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/todayManage")
public class TodayController {
    @Autowired
    private TodayManageService todayManageService;

    /**
     * 获取今日统计信息
     * @param userId
     * @return
     */
    @GetMapping("/statistics")
    public MessageBeanT getTodayStatistics(@RequestParam(value = "userId") Long userId) {
        StatisticsVO statisticsVO = todayManageService.getTodayStatistics(userId);
        return MessageBeanT.success(statisticsVO);
    }
}
