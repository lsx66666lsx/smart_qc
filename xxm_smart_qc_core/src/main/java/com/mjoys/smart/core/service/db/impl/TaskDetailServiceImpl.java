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
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.mapper.TaskDetailMapper;
import com.mjoys.smart.core.vo.TaskDetailVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class TaskDetailServiceImpl extends ServiceImpl<TaskDetailMapper, TaskDetailEntity>
    implements TaskDetailService {
    @Autowired
    private TaskDetailMapper taskDetailMapper;


    @Override
    public Page<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO) {
        Page<TaskDetailEntity> page = Page.of(taskDetailDTO.getPage(), taskDetailDTO.getPageSize());
        page.addOrder(new OrderItem().setColumn("update_time").setAsc(false));
        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .in(TaskDetailEntity::getQcObject, taskDetailDTO.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object) ?
                        Collections.singletonList(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)
                        : Arrays.asList(BusinessConstants.TaskDetailConstants.AI_QC_Object, BusinessConstants.TaskDetailConstants.MANUAL_QC_Object))
                .eq(TaskDetailEntity::getTaskId, taskDetailDTO.getTaskId())
                .eq(TaskDetailEntity::getQcType, taskDetailDTO.getQcType())
                .eq(taskDetailDTO.getId() != null, TaskDetailEntity::getId, taskDetailDTO.getId())
                .eq(taskDetailDTO.getResId() != null, TaskDetailEntity::getResId, taskDetailDTO.getResId())
                .like(StringUtils.isNotBlank(taskDetailDTO.getCustReceiver()), TaskDetailEntity::getCustReceiver, taskDetailDTO.getCustReceiver())
                .eq(taskDetailDTO.getQcAiStatus() != null, TaskDetailEntity::getQcAiStatus, taskDetailDTO.getQcAiStatus())
                .eq(taskDetailDTO.getQcCrmStatus() != null, TaskDetailEntity::getQcCrmStatus, taskDetailDTO.getQcCrmStatus())
                .eq(taskDetailDTO.getIsManualModified() != null, TaskDetailEntity::getIsManualModified, taskDetailDTO.getIsManualModified());
        page = page(page, queryWrapper);
        Page<TaskDetailVO> pageVO = new Page<>();
        if(StringUtils.isNotBlank(taskDetailDTO.getTriggerQualityRule())){
            List<String> requiredRules = Arrays.asList(taskDetailDTO.getTriggerQualityRule().split("[,]"));
            List<TaskDetailEntity> filteredRecords = page.getRecords().stream()
                    .filter(entity -> containsAllRules(entity.getTriggerQualityRule(), requiredRules))
                    .collect(Collectors.toList());
            if(filteredRecords.isEmpty()){
                return pageVO;
            }
            pageVO.setRecords(BeanUtil.copyToList(filteredRecords, TaskDetailVO.class));
            pageVO.setTotal(filteredRecords.size());
            return pageVO;
        }
        pageVO.setRecords(BeanUtil.copyToList(page.getRecords(), TaskDetailVO.class));
        pageVO.setTotal(page.getTotal());
        return pageVO;
    }

    private boolean containsAllRules(String triggerQualityRule, List<String> requiredRules) {
        if (StringUtils.isBlank(triggerQualityRule) || requiredRules.isEmpty()) {
            return false;
        }
        Set<String> existingRules = new HashSet<>(Arrays.asList(triggerQualityRule.split("[,]")));
        return existingRules.containsAll(requiredRules);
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
    public List<Map<String, Object>> countQcAiStatusByTaskId(Integer taskId) {
        return taskDetailMapper.countQcAiStatusByTaskId(taskId);
    }

    /**
     * 根据AI质检状态获取质检详情列表
     * @param taskId
     * @param qcAiStatus
     * @return
     */
    @Override
    public List<TaskDetailEntity> getTaskDetailByQCStatus(Integer taskId,Integer qcAiStatus) {
        QueryWrapper<TaskDetailEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_id", taskId)
                .ne("qc_ai_status", qcAiStatus);
        List<TaskDetailEntity> list = list(queryWrapper);
        return list;
    }
    /**
     * 根据AI质检状态获取质检详情列表
     * @param taskId
     * @param qcCrmStatus
     * @return
     */
    @Override
    public List<TaskDetailEntity> getTaskCrmByQCStatus(Integer taskId,Integer qcCrmStatus) {
        QueryWrapper<TaskDetailEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_id", taskId)
                .eq("qc_crm_status", qcCrmStatus);
        List<TaskDetailEntity> list = list(queryWrapper);
        return list;
    }

    @Override
    public List<Map<String, Object>> countQcCrmStatusByTaskId(Integer taskId) {
        return taskDetailMapper.countQcCrmStatusByTaskId(taskId);
    }
}




