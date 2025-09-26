package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.entity.DialResultVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DataAdditionalManageService {
    @Resource
    private TaskDetailManageService taskDetailManageService;

    @Resource
    private TaskConditionGroupManageService ruleConditionGroupManageService;

    @Resource
    private FieldMetadataManageService fieldMetadataManageService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    @Resource
    private TaskManageService taskManageService;
    @Transactional(rollbackFor = Exception.class)
    public AiSmartDialQcMsg dialDataAdditional(Integer dialId,List<TaskEntity> taskList){
        //存储组装后的任务详情
        List<TaskDetailEntity> taskDetailList = new ArrayList<>();
        //符合条件并且是AI外呼质检
        List<Integer> aiQcTaskIdList = new ArrayList<>();
        //符合条件、AI质检、并且已有数据全部质检完成（修改状态）
        List<Integer> aiQcTaskIdAndQCStatus = new ArrayList<>();
        for (TaskEntity task : taskList) {
            //判断该任务中的任务详情数据量是否达到最大值
            Integer count =taskDetailManageService.countByTaskId(task.getId());
            if (count>= BusinessConstants.TaskDetailConstants.TASK_DETAIL_Max_DATA_COUNT){
                log.info("任务{}中的质检任务详情数已满",task.getTaskName());
                continue;
            }
            //获取质检任务条件组
            List<ConditionGroup> conditionGroupByTaskId=ruleConditionGroupManageService.getConditionGroupByTaskId(task.getId());
            //根据任务条件组进行拼接SQL语句
            String result = fieldMetadataManageService.generateWhereSql(conditionGroupByTaskId, BusinessConstants.TaskConstants.AI_QC_Object);
            String whereSql = result+"and t1.id="+dialId;
            //增加话单
            DialResultVo dialResultVo = fieldMetadataFeignClient.queryNewAiDialResult(whereSql, BusinessConstants.SecurityConstants.FROM_IN);

            if (dialResultVo== null|| dialResultVo.getCustReceiver()== null){
                log.info("该话单{}不符合质检任务{}的条件要求",dialId,task.getTaskName());
                continue;
            }
            TaskDetailEntity taskDetailEntity = new TaskDetailEntity().setTaskId(task.getId())
                    .setResId(dialId)
                    .setCustReceiver(dialResultVo.getCustReceiver())
                    .setQcCrmStatus(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING)
                    .setIsManualModified(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_NOT_MODIFY)
                    .setQcType(task.getQcType())
                    .setQcObject(BusinessConstants.TaskConstants.AI_QC_Object);
            //如果任务类型是AI质检，则将任务id添加质检任务集合中
            if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
                taskDetailEntity.setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING);
                aiQcTaskIdList.add(task.getId());
                //如果任务是质检完成，则将任务id添加质检任务集合中（因为新增该数据后，任务会转化为进行中）
                if (task.getQcStatus().equals(BusinessConstants.TaskConstants.TASK_STATUS_FINISH)){
                    aiQcTaskIdAndQCStatus.add(task.getId());
                }
            }
            //将符合条件的任务添加进集合（类型是AI质检和人工质检）
            taskDetailList.add(taskDetailEntity);
        }
        if (taskDetailList.size()==0){
            log.info("没有符合条件的质检任务");
            return new AiSmartDialQcMsg();
        }
        //将符合条件的任务生成对应的任务详情并存储到数据库中
        Boolean saveBatch =taskDetailManageService.saveBatch(taskDetailList);
        //批量更新任务状态
        taskManageService.updateBatchTask(aiQcTaskIdAndQCStatus,BusinessConstants.TaskConstants.TASK_STATUS_RUNNING);
        //需要AI质检的任务id和任务详情id
        Map<Integer, Long> map = new HashMap<>();
        taskDetailList.stream().forEach(taskDetailEntity -> {
            if (aiQcTaskIdList.contains(taskDetailEntity.getTaskId())) {
                // 该任务ID在aiQcTaskIdList集合中，将任务ID和任务详情ID添加进map中
                map.put(taskDetailEntity.getTaskId(), taskDetailEntity.getId());
            }
        });
        return new AiSmartDialQcMsg(dialId, map, aiQcTaskIdAndQCStatus);
    }
}
