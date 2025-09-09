package com.mjoys.smart.core.controller;

import cn.hutool.core.bean.BeanUtil;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.vo.TaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/taskManage")
@Slf4j
public class TaskManageController {
    @Autowired
    private TaskManageService taskManageService;

    /**
     * 编辑质检任务
     */
    @PostMapping("/updateTask")
    public MessageBeanT updateTask(@RequestBody TaskDTO taskDTO){
        log.info("编辑质检任务" + taskDTO);
        if(taskDTO.getId() == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        if(taskDTO.getTaskName() ==null){
            log.error("任务名称不能为空");
            return MessageBeanT.fail("任务名称不能为空");
        }
        if(taskDTO.getUserId() == null){
            log.error("审核员不能为空");
        }
        if(taskDTO.getQcType() == null){
            log.error("质检类型不能为空");
            return MessageBeanT.fail("质检类型不能为空");
        }
        //TODO 查询任务是否存在
        if(taskManageService.getTaskById(taskDTO.getId()) == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        log.info("用户：{} 编辑id为{}的任务", "admin", taskDTO.getId());
        return taskManageService.updateTask(taskDTO) ? MessageBeanT.success() : MessageBeanT.fail("更新任务失败");
    }
    /**
     * 删除质检任务
     */
    @GetMapping("/delTask")
    public MessageBeanT delTask(@RequestParam("id") Integer id){
        log.info("删除id为{}的任务", id);
        if(id == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        //TODO 判断质检任务状态
        if(taskManageService.getTaskById(id).getQcStatus() == 1){
            log.error("任务正在执行中,请先将任务暂停");
            return MessageBeanT.fail("任务正在执行中，请先将任务暂停");
        }
        log.info("用户：{} 删除id为{}的任务", "admin", id);
        return taskManageService.delTask(id) ? MessageBeanT.success() : MessageBeanT.fail("删除任务失败");
    }
    /**
     * 暂停质检任务
     */
    @GetMapping("/stopTask")
    public MessageBeanT stopTask(@RequestParam("id") Integer id){
        log.info("暂停id为{}的任务", id);
        if(id == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        if(taskManageService.getTaskById(id) == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        return taskManageService.stopTask(id) ? MessageBeanT.success() : MessageBeanT.success("暂停任务成功");
    }
    /**
     *根据id查询任务信息
     */
    @GetMapping("/getTask")
    public MessageBeanT getTask(@RequestParam("id") Integer id){
        log.info("查询id为{}的任务信息", id);
        if(id == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        TaskEntity task = taskManageService.getTaskById(id);
        if(task == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        TaskVO taskVO = new TaskVO();
        BeanUtil.copyProperties(task, taskVO);
        return MessageBeanT.success(taskVO);
    }
}
