package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.entity.TaskDetailResultEntity;
import com.mjoys.smart.core.service.db.TaskDetailResultService;
import com.mjoys.smart.entity.RuleCheckResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TaskDetailResultManageService {
    @Resource
    private TaskDetailManageService taskDetailManageService;

    @Resource
    private TaskDetailResultService taskDetailResultService;

    @Transactional(rollbackFor = Exception.class)
    public Boolean updateQcResult(Map<Integer, Long> map, List<RuleCheckResult> ruleCheckResults) {
        Boolean result=taskDetailManageService.updateBatchTaskDetail(map);
        if (!result) {
            return false;
        }
        Boolean result1=this.saveBatchTaskDetailResult(map, ruleCheckResults);
        return result&&result1;
    }

    private Boolean saveBatchTaskDetailResult(Map<Integer, Long> map, List<RuleCheckResult> ruleCheckResults) {
        //根据任务id和任务详情id以及质检结果进行组装任务详情结果集合进行批量存储
        List<TaskDetailResultEntity> resultList = new ArrayList<>();
        for(Map.Entry<Integer, Long> entry:map.entrySet()){
            Integer taskId = entry.getKey();
            Long taskDetailId = entry.getValue();
            for (RuleCheckResult ruleCheckResult : ruleCheckResults){

                TaskDetailResultEntity taskDetailResultEntity = new TaskDetailResultEntity();
                taskDetailResultEntity.setTaskId(taskId)
                        .setTaskDetailId(taskDetailId)
                        .setQcResultType(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)
                        .setRuleCode(ruleCheckResult.getRuleId())
                        .setRuleDesc(ruleCheckResult.getReason())
                        .setExcRecord(ruleCheckResult.getAbnormalDialog())
                        .setCreatedBy("AI");
                resultList.add(taskDetailResultEntity);
            }
        }
        if (resultList.isEmpty()) {
            return true;
        }
        return taskDetailResultService.saveBatch(resultList);
    }

    public void delByTaskId(Integer id) {
        taskDetailResultService.remove(new LambdaQueryWrapper<TaskDetailResultEntity>()
                .eq(TaskDetailResultEntity::getTaskId, id));
    }
}
