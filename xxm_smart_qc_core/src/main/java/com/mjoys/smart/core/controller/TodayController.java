package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.dto.TodayQueryDTO;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.biz.TodayManageService;
import com.mjoys.smart.core.vo.StatisticsVO;
import com.mjoys.smart.core.vo.TodoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todayManage")
@Slf4j
public class TodayController {
    @Autowired
    private TodayManageService todayManageService;

    /**
     * 获取今日统计信息
     * @param userId
     * @return
     */
    @GetMapping("/statistics")
    public MessageBeanT getTodayStatistics(@RequestParam(value = "userId") Integer userId) {//TODO 获取登录用户
        log.info("开始获取今日统计信息");
        StatisticsVO statisticsVO = todayManageService.getTodayStatistics(userId);
        return MessageBeanT.success(statisticsVO);
    }

    /**
     * 获取今日待办数据
     */
    @PostMapping("/getTodayTodoList")
    public MessageBeanT getTodayTodoList(@RequestBody TodayQueryDTO todayQueryDTO, @RequestParam(value = "userId") Integer userId){// TODO 获取登录用户
        log.info("开始获取今日待办数据");
        List<TodoVO> todoVOList = todayManageService.getTodoList(todayQueryDTO,userId);
        return MessageBeanT.success(todoVOList);
    }
}
