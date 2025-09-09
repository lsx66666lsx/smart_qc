package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.service.biz.TaskDetailManageService;
import com.mjoys.smart.core.vo.TaskDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/taskDetailManage")
@Slf4j
public class TaskDetailManageController {
    @Autowired
    private TaskDetailManageService taskDetailManageService;
    /**
     * 分页查询任务详情列表
     * @param taskDetailDTO
     * @return
     */
    @PostMapping("/getTaskDetailList")
    public MessageBeanT getTaskDetailList(@RequestBody TaskDetailDTO taskDetailDTO){
        if(taskDetailDTO.getQcType() == null){
            log.error("质检类型不能为空");
            return MessageBeanT.fail("质检类型不能为空");
        }
        if(taskDetailDTO.getQcObject() == null){
            log.error("质检对象不能为空");
            return MessageBeanT.fail("质检对象不能为空");
        }
        List<TaskDetailVO> taskDetailVOList = taskDetailManageService.getTaskDetailList(taskDetailDTO);
        if(taskDetailVOList.isEmpty()){
            return MessageBeanT.noData();
        }
        return MessageBeanT.success(taskDetailVOList);
    }
}
