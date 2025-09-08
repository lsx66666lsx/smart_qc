package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.vo.TaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.beans.Transient;

@Service
public class TaskManageService {
    @Autowired
    private TaskService taskService;
    public boolean updateTask(TaskDTO taskDTO) {
        LambdaUpdateWrapper<TaskEntity> updateWrapper = new LambdaUpdateWrapper<TaskEntity>()
                .set(TaskEntity::getTaskName, taskDTO.getTaskName())
                .set(TaskEntity::getTaskDes, taskDTO.getTaskDes())
                .set(TaskEntity::getUserId, taskDTO.getUserId())
                .set(TaskEntity::getIsAdditional, taskDTO.getIsAdditional())
                .set(TaskEntity::getUpdateTime, taskDTO.getUpdateTime())
                .eq(TaskEntity::getId, taskDTO.getId());

        return taskService.update(updateWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean delTask(Integer id) {
        //TODO 根据任务id删除任务详情结果表中的数据

        //TODO 根据任务id删除任务详情表中的数据

        //TODO 根据任务id获取对应任务规则组表的id集合

        //TODO 根据id集合批量删除任务规则

        //TODO 根据任务id删除任务规则组
        if(taskService.getById(id).getQcObject() == 2){
            //TODO 根据任务id获取录音分析表中文件路径
            //TODO 根据文件路径删除文件
            //TODO 根据任务id删除录音分析表中的数据
        }
        return taskService.removeById(id);

    }

    public TaskEntity getTaskById(Integer id) {
        return taskService.getById(id);
    }

    public void pauseTask(Integer id) {
        taskService.update().lambda()
                .set(TaskEntity::getQcStatus, 2)
                .eq(TaskEntity::getId, id);
    }
}
