package com.mjoys.smart.core.service.biz;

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
    public List<WorkbenchVO> queryWorkbench(WorkbenchQueryDTO workbenchQueryDTO, Integer userId) {
        List<TaskEntity> tasks = Optional.ofNullable(taskManageService.getTasksByNameAndUserId(workbenchQueryDTO, userId)).orElse(Collections.emptyList());
        if(!tasks.isEmpty()){
            return tasks.stream().map( task -> {
                WorkbenchVO workbenchVO = new WorkbenchVO();
                int taskId = task.getId();
                workbenchVO.setId(taskId);
                workbenchVO.setModelName(modelManageService.getModelNameById(task.getModelId()));
                workbenchVO.setTaskName(task.getTaskName());
                workbenchVO.setQcType(task.getQcType());
                workbenchVO.setCrmQcStatus(task.getCrmQcStatus());
                Map<Integer, Long> qcCrmStatusMap = taskDetailManageService.countQcCrmStatusByTaskId(taskId);
                if (qcCrmStatusMap == null) {
                    qcCrmStatusMap = Collections.emptyMap();
                }
                Long remainCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L);
                Long qcedCallCount = qcCrmStatusMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);
                workbenchVO.setRemainCallCount(remainCallCount.intValue());
                workbenchVO.setQcedCallCount(qcedCallCount.intValue());
                Long callTotalCount = remainCallCount + qcedCallCount;
                if(callTotalCount > 0){
                    BigDecimal qcRate = BigDecimal.valueOf((qcedCallCount.doubleValue() / callTotalCount) * 100);
                    workbenchVO.setQcRate(qcRate.setScale(2, RoundingMode.HALF_UP).doubleValue());
                }else {
                    workbenchVO.setQcRate(0.0);
                }
                return workbenchVO;
            }).toList();
        } else {
            return Collections.emptyList();
        }

    }
}
