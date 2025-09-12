package com.mjoys.smart.core.service.db.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.entity.RecordAnalyEntity;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.mapper.CrmCallLogMapper;
import com.mjoys.smart.core.mapper.DialResultMapper;
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.mapper.TaskDetailMapper;
import com.mjoys.smart.core.vo.TaskDetailVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;


@Service
public class TaskDetailServiceImpl extends ServiceImpl<TaskDetailMapper, TaskDetailEntity>
    implements TaskDetailService {
    @Autowired
    private TaskDetailMapper taskDetailMapper;
    @Autowired
    private RecordAnalyMapper recordAnalyMapper;
    @Autowired
    private DialResultMapper dialResultMapper;
    @Autowired
    private CrmCallLogMapper crmCallLogMapper;



    @Override
    public List<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO) {
        Page<TaskDetailEntity> page = Page.of(taskDetailDTO.getPage(), taskDetailDTO.getPageSize());
        page.addOrder(new OrderItem().setColumn("update_time").setAsc(false));
        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .eq(taskDetailDTO.getId() != null, TaskDetailEntity::getId, taskDetailDTO.getId())
                .eq(taskDetailDTO.getResId() != null, TaskDetailEntity::getResId, taskDetailDTO.getResId())
                .like(StringUtils.isNotBlank(taskDetailDTO.getCustReceiver()), TaskDetailEntity::getCustReceiver, taskDetailDTO.getCustReceiver())
                .eq(taskDetailDTO.getQcAiStatus() != null, TaskDetailEntity::getQcAiStatus, taskDetailDTO.getQcAiStatus())
                .eq(taskDetailDTO.getQcCrmStatus() != null, TaskDetailEntity::getQcCrmStatus, taskDetailDTO.getQcCrmStatus())
                .eq(taskDetailDTO.getIsManualModified() != null, TaskDetailEntity::getIsManualModified, taskDetailDTO.getIsManualModified())
                .like(StringUtils.isNotBlank(taskDetailDTO.getTriggerQualityRule()), TaskDetailEntity::getTriggerQualityRule, taskDetailDTO.getTriggerQualityRule());
        page(page, queryWrapper);
        List<TaskDetailEntity> records = page.getRecords();
        if(records.isEmpty()){
            return Collections.emptyList();
        }
        return BeanUtil.copyToList(records, TaskDetailVO.class);
    }
    @Override
    public String getRecordFile(Long id) {
        RecordAnalyEntity recordAnalyEntity = recordAnalyMapper.selectOne(new LambdaQueryWrapper<RecordAnalyEntity>().eq(RecordAnalyEntity::getTaskDetailId, id));
        if(recordAnalyEntity == null){
            return null;
        }
        return recordAnalyEntity.getFilePath();
    }

    @Override
    public String getRecordFileByResId(Integer resId) {
        return dialResultMapper.selectCallRecordPathById(resId);
    }

    @Override
    public String getRecordFileByResIdFromLog(Integer resId) {
        return crmCallLogMapper.selectCallRecordPathById(resId);
    }

    @Override
    public List<Map<String, Object>> listMapsByTaskIds(List<Integer> taskIds, LocalDateTime startTime, LocalDateTime endTime) {
        return taskDetailMapper.listMapsByTaskIds(taskIds, startTime, endTime);
    }

    @Override
    public Integer countByTaskId(Integer taskId) {
        QueryWrapper<TaskDetailEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_id", taskId);
        return Math.toIntExact(count(queryWrapper));
    }

    @Override
    public List<Map<String, Object>> countByQcAiStatus(Integer taskId) {
        return taskDetailMapper.countByQcAiStatus(taskId);
    }

    @Override
    public List<TaskDetailEntity> getTaskDetailByQCStatus(Integer taskId,Integer qcAiStatus) {
        QueryWrapper<TaskDetailEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_id", taskId)
                .eq("qc_ai_status", qcAiStatus);
        List<TaskDetailEntity> list = list(queryWrapper);
        return list;
    }
}




