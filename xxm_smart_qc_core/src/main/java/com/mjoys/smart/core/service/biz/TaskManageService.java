package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.dto.TodayQueryDTO;
import com.mjoys.smart.core.dto.WorkbenchQueryDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.vo.StatisticsVO;
import com.mjoys.smart.core.vo.TaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.mjoys.smart.core.entity.RecordAnalyEntity;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;

@Service
public class TaskManageService {
    @Autowired
    private TaskService taskService;
    @Autowired
    private TaskDetailManageService taskDetailManageService;
    @Autowired
    private RecordAnalyMapper recordAnalyMapper;

    public boolean updateTask(TaskDTO taskDTO) {
        LambdaUpdateWrapper<TaskEntity> updateWrapper = new LambdaUpdateWrapper<TaskEntity>()
                .set(TaskEntity::getTaskName, taskDTO.getTaskName())
                .set(TaskEntity::getTaskDes, taskDTO.getTaskDes())
                .set(TaskEntity::getUserId, taskDTO.getUserId())
                .set(TaskEntity::getIsAdditional, taskDTO.getIsAdditional())
                .set(TaskEntity::getUpdateTime, LocalDateTime.now())
                .eq(TaskEntity::getId, taskDTO.getId());

        return taskService.update(updateWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean delTask(Integer id) throws IOException {
        //TODO 根据任务id删除任务详情结果表中的数据

        //TODO 根据任务id删除任务详情表中的数据
        taskDetailManageService.delTaskDetailsByTaskId(id);

        //TODO 根据任务id获取对应任务规则组表的id集合


        //TODO 根据id集合批量删除任务规则

        //TODO 根据任务id删除任务规则组
        if (taskService.getById(id).getQcObject() == 2) {
            //根据任务id获取录音文件路径
            String recordFile = taskDetailManageService.getRecordFile(Long.valueOf(id));
            //删除录音文件
            deleteRecordFile(recordFile);
            //删除录音分析表中的数据
            recordAnalyMapper.delete(new LambdaUpdateWrapper<RecordAnalyEntity>().eq(RecordAnalyEntity::getTaskId, id));
        }
        return taskService.removeById(id);
    }

    public TaskEntity getTaskById(Integer id) {
        return taskService.getById(id);
    }

    public boolean stopTask(Integer id) {
        return taskService.lambdaUpdate()
                .set(TaskEntity::getQcStatus, 2)
                .eq(TaskEntity::getId, id).update();
    }

    public void deleteRecordFile(String filePath) throws IOException {
        File recordFile = new File(filePath);
        FileUtils.delete(recordFile);
        // 或者使用 FileUtils.forceDelete(recordFile); // 这个方法更强大，可以删除非空目录
    }

    //查询所有追加并且质检对象是Ai转人工的任务信息
    public List<TaskEntity> getAdditionalTask(Integer qcObject) {
        return taskService.getAdditionalTask(qcObject);
    }

    public List<TaskVO> getTasks(TaskDTO taskDTO) {
        return  null;
    }

    public List<TaskEntity> getTasksByUserId(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.atStartOfDay();
        LocalDateTime endTime = today.atTime(23, 59, 59);
        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getUserId, userId)
                .in(TaskEntity::getQcStatus, 0,1)
                .ge(TaskEntity::getCreateTime, startTime)
                .le(TaskEntity::getCreateTime, endTime);
        return taskService.list(queryWrapper);
    }

    public List<TaskEntity> getTasksByUserIdAndQcType(Long userId, TodayQueryDTO todayQueryDTO) {
        Page<TaskEntity> page = new Page<>(todayQueryDTO.getPage(), todayQueryDTO.getPageSize());
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.atStartOfDay();
        LocalDateTime endTime = today.atTime(23, 59, 59);
        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getUserId, userId)
                .eq(TaskEntity::getQcType, todayQueryDTO.getQcType())
                .in(TaskEntity::getQcStatus, 0,1)
                .ge(TaskEntity::getCreateTime, startTime)
                .le(TaskEntity::getCreateTime, endTime);
        return taskService.page(page, queryWrapper).getRecords();
    }

    public List<TaskEntity> getTasksByNameAndUserId(WorkbenchQueryDTO workbenchQueryDTO, Long userId) {
        Page<TaskEntity> page = new Page<>(workbenchQueryDTO.getPage(), workbenchQueryDTO.getPageSize());

        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getUserId, userId)
                .like(workbenchQueryDTO.getTaskName() != null,TaskEntity::getTaskName, workbenchQueryDTO.getTaskName())
                .in(TaskEntity::getQcStatus, workbenchQueryDTO.getTaskType());

        return taskService.page(page, queryWrapper).getRecords();
    }
}
