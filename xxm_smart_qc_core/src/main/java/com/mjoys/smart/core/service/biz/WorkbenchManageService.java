package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.WorkbenchQueryDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.vo.WorkbenchVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class WorkbenchManageService {
    @Autowired
    private TaskManageService taskManageService;
    @Autowired
    private ModelManageService modelManageService;
    @Autowired
    private TaskDetailManageService taskDetailManageService;
    public Page<WorkbenchVO> queryWorkbench(WorkbenchQueryDTO workbenchQueryDTO, Integer userId) {
        Page<TaskEntity> page = taskManageService.getTasksByNameAndUserId(workbenchQueryDTO, userId);

        List<TaskEntity> tasks = Optional.ofNullable(page.getRecords()).orElse(Collections.emptyList());
        if(!tasks.isEmpty()){
            List<WorkbenchVO> list = tasks.stream().map(task -> {
                WorkbenchVO workbenchVO = new WorkbenchVO();
                int taskId = task.getId();
                workbenchVO.setId(taskId);
                workbenchVO.setModelId(task.getModelId());
                workbenchVO.setModelName(modelManageService.getModelNameById(task.getModelId()));
                workbenchVO.setTaskName(task.getTaskName());
                workbenchVO.setQcType(task.getQcType());
                workbenchVO.setAiQcStatus(task.getAiQcStatus());
                workbenchVO.setCrmQcStatus(task.getCrmQcStatus());
                workbenchVO.setQcObject(task.getQcObject());
                Map<Integer, Long> qcCrmStatusMap = taskDetailManageService.countQcCrmStatusByTaskId(taskId);
                if (qcCrmStatusMap == null) {
                    qcCrmStatusMap = Collections.emptyMap();
                }
                Long remainCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L);
                Long qcedCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);

                Long totalCallCount = remainCallCount + qcedCallCount;

                if (totalCallCount > 0) {
                    BigDecimal qcRate = BigDecimal.valueOf((qcedCallCount.doubleValue() / totalCallCount) * 100);
                    workbenchVO.setQcRate(qcRate.setScale(2, RoundingMode.HALF_UP).doubleValue());
                } else {
                    workbenchVO.setQcRate(0.0);
                }
                workbenchVO.setRemainCallCount(remainCallCount.intValue());
                workbenchVO.setQcedCallCount(qcedCallCount.intValue());
                workbenchVO.setTotalCallCount(totalCallCount.intValue());
                return workbenchVO;
            }).toList();
            Page<WorkbenchVO> pageVO = new Page<>();
            pageVO.setRecords(list);
            pageVO.setTotal(page.getTotal());
            return pageVO;
        } else {
            return new Page<>();
        }
    }
}
