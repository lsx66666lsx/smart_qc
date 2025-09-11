package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.service.biz.TaskDetailManageService;
import com.mjoys.smart.core.vo.TaskDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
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

    /**
     * 查询某任务详情的录音文件
     */
    @PostMapping("/getRecordFile")
    public MessageBeanT getRecordFile(@RequestBody TaskDetailDTO taskDetailDTO){
        if(taskDetailDTO.getId() == null){
            log.error("任务详情id不能为空");
            return MessageBeanT.fail("任务详情id不能为空");
        }
        if(taskDetailDTO.getQcType() == null){
            log.error("质检类型不能为空");
            return MessageBeanT.fail("质检类型不能为空");
        }
        if(taskDetailDTO.getQcObject() == null){
            log.error("质检对象不能为空");
            return MessageBeanT.fail("质检对象不能为空");
        }
        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(taskDetailDTO.getId());
        if( taskDetail== null){
            log.error("任务详情不存在");
            return MessageBeanT.fail("任务详情不存在");
        }
        switch (taskDetailDTO.getQcType()) {
            case 0 -> {
                //TODO 根据任务详情中通话记录id去t_dial_result表中查询录音文件存储位置
                String recordFilePath = taskDetailManageService.getRecordFileByResId(taskDetail.getResId());
                if(StringUtils.isBlank(recordFilePath)){
                    log.error("录音文件不存在");
                    return MessageBeanT.fail("录音文件不存在");
                }
                return MessageBeanT.success(recordFilePath);
            }
            case 1 -> {
                //TODO 根据任务详情中通话记录id去t_crm_call_log表中查询录音文件存储位置
                String recordFilePath = taskDetailManageService.getRecordFileByResIdFromLog(taskDetail.getResId());
                if(StringUtils.isBlank(recordFilePath)){
                    log.error("录音文件不存在");
                    return MessageBeanT.fail("录音文件不存在");
                }
                return MessageBeanT.success(recordFilePath);
            }
            case 2 -> {
                String recordFilePath =taskDetailManageService.getRecordFile(taskDetailDTO.getId());
                if(StringUtils.isBlank(recordFilePath)){
                    log.error("录音文件不存在");
                    return MessageBeanT.fail("录音文件不存在");
                }
                return MessageBeanT.success(recordFilePath);
            }
            default -> {
                log.error("质检类型不支持");
                return MessageBeanT.fail("质检类型不支持");
            }
        }
    }
    /**
     * 任务详情的重试按钮
     */
    @PostMapping("/retry")
    public MessageBeanT retry(@RequestBody TaskDetailDTO taskDetailDTO){
        return MessageBeanT.success();
    }

    /**
     * 任务详情的重试按钮
     */
    @PostMapping("/retryBatch")
    public MessageBeanT retryBatch(@RequestBody TaskDetailDTO taskDetailDTO){
        return MessageBeanT.success();
    }
}
