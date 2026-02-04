package com.mjoys.smart.core.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.config.auth.CurrentUser;
import com.mjoys.smart.core.dto.TodayQueryDTO;
import com.mjoys.smart.core.service.biz.TodayManageService;
import com.mjoys.smart.core.vo.StatisticsVO;
import com.mjoys.smart.core.vo.TodoVO;
import com.mjoys.uac.common.pojo.PreUacUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    public MessageBeanT getTodayStatistics(@RequestParam(value = "userId") Integer userId,
                                           @CurrentUser PreUacUser user) {
        StatisticsVO statisticsVO = todayManageService.getTodayStatistics(userId);
        return MessageBeanT.success(statisticsVO);
    }

    /**
     * 获取今日待办数据
     */
    @PostMapping("/getTodayTodoList")
    public MessageBeanT getTodayTodoList(@RequestBody TodayQueryDTO todayQueryDTO, @RequestParam(value = "userId") Integer userId,
                                         @CurrentUser PreUacUser user){
        Page<TodoVO> pageVO = todayManageService.getTodoList(todayQueryDTO,userId);
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(), CodeEnum.SUCCESS.getDesc(), pageVO.getRecords(), pageVO.getTotal());
    }
}
