package com.mjoys.smart.core.service.biz;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.entity.ModelEntity;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.entity.DialContentVo;
import com.mjoys.smart.entity.DialResultVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    @Autowired
    private ModelManageService modelManageService;

    @Transactional(rollbackFor = Exception.class)
    public List<DialBatchQualityCheckRequest> dialDataAdditional(Integer dialId,List<TaskEntity> taskList,Integer qcObject){
        //存储组装后的任务详情
        List<TaskDetailEntity> taskDetailList = new ArrayList<>();
        //符合条件并且是AI外呼质检
        List<TaskEntity> aiQcTaskList = new ArrayList<>();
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
            String result = fieldMetadataManageService.generateWhereSql(conditionGroupByTaskId, qcObject);
            String whereSql = result+"and t1.id="+dialId;
            //增加话单|
            DialResultVo dialResultVo=null;
            if (qcObject== BusinessConstants.TaskConstants.AI_QC_Object){
                dialResultVo = fieldMetadataFeignClient.queryNewAiDialResult(whereSql );
            }else if (qcObject== BusinessConstants.TaskConstants.MANUAL_QC_Object){
                dialResultVo = fieldMetadataFeignClient.queryNewCrmDialResult(whereSql );

            }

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
                    .setQcObject(qcObject)
                    .setCreatedBy(task.getCreatedBy());
            //如果任务类型是AI质检并且任务未暂停，则将任务id添加质检任务集合中
            if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)&&!task.getAiQcStatus().equals(BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP)){
                taskDetailEntity.setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING);
                aiQcTaskList.add(task);
                //如果任务是质检完成，则将任务id添加质检任务集合中（因为新增该数据后，任务会转化为进行中）
                if (task.getAiQcStatus().equals(BusinessConstants.TaskConstants.AI_TASK_STATUS_FINISH)){
                    aiQcTaskIdAndQCStatus.add(task.getId());
                }
            }
            //将符合条件的任务添加进集合（类型是AI质检和人工质检）
            taskDetailList.add(taskDetailEntity);
        }
        if (taskDetailList.size()==0){
            log.info("没有符合条件的质检任务");
            return new ArrayList<>();
        }
        //将符合条件的任务生成对应的任务详情并存储到数据库中（包括AI质检和人工质检的部分）
        Boolean saveBatch =taskDetailManageService.saveBatch(taskDetailList);
        //批量更新任务状态(AI质检状态以及完成时间)并清除完成时间
        if (aiQcTaskIdAndQCStatus.size()==0){
            return new ArrayList<>();
        }
        taskManageService.updateBatchTask(aiQcTaskIdAndQCStatus,BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING, null);

        DialContentVo dialContentVo;
        if (qcObject==BusinessConstants.TaskConstants.AI_QC_Object){
            //获取AI外呼内容
            dialContentVo=fieldMetadataFeignClient.queryAiDialContent(dialId);
        }else{
            dialContentVo=fieldMetadataFeignClient.queryCrmDialContent(dialId);
        }

        //获取需要AI质检的任务id
        List<Integer> list = aiQcTaskList.stream().map(task -> task.getId()).collect(Collectors.toList());
        //需要AI质检的任务id和任务详情id
        List<DialBatchQualityCheckRequest> dialBatchQualityRequestList = new ArrayList<>();
        taskDetailList.stream().forEach(taskDetailEntity -> {
            if (list.contains(taskDetailEntity.getTaskId())) {
                //拼接批量进行AI质检的请求参数
                DialBatchQualityCheckRequest request = new DialBatchQualityCheckRequest()
                        .setTaskId(taskDetailEntity.getTaskId())
                        .setTaskDetailId(taskDetailEntity.getId())
                        .setDialContentVo(new DialContentVo().setDialId(dialId).setContent(dialContentVo.getContent()))
                        .setAiQcTaskIdAndQCStatus(aiQcTaskIdAndQCStatus);
                //获取该AI质检任务使用的模型的apiKey
                aiQcTaskList.stream().filter(task -> task.getId().equals(taskDetailEntity.getTaskId()))
                        .forEach(task -> {
                                    request.setApiKey(modelManageService.getModelInfo(
                                            new ModelEntity().setId(task.getModelId())
                                                    .setModelType(BusinessConstants.ModelConstants.MODEL_TYPE_AI))
                                            .getApiKey());
                        });
                dialBatchQualityRequestList.add(request);
            }
        });
        return dialBatchQualityRequestList;
    }
}
