package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.vo.TaskDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskDetailManageService {
    @Autowired
    private TaskDetailService taskDetailService;
    public List<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO) {
        List<TaskDetailVO> taskDetailVOList = taskDetailService.getTaskDetailList(taskDetailDTO);
        return taskDetailVOList;
    }

    public TaskDetailEntity getTaskDetailById(Long id) {
        return taskDetailService.getById(id);
    }

    public String getRecordFile(Long id) {
        return taskDetailService.getRecordFile(id);
    }

    public void delTaskDetailsByTaskId(Integer id) {
        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .eq(TaskDetailEntity::getTaskId, id);
        taskDetailService.remove(queryWrapper);
    }

    public String getRecordFileByResId(Integer resId) {
        return taskDetailService.getRecordFileByResId(resId);
    }

    public String getRecordFileByResIdFromLog(Integer resId) {
        return taskDetailService.getRecordFileByResIdFromLog(resId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean saveBatch(List<TaskDetailEntity> taskDetailList) {
        boolean success = taskDetailService.saveBatch(taskDetailList);
        return success;
    }
}
