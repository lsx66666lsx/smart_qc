package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.common.exception.BusinessException;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.dto.TaskDetailResultDTO;
import com.mjoys.smart.core.dto.request.TaskDetailResultRequest;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskDetailResultEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.db.TaskDetailResultService;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.vo.CallRecordVO;
import com.mjoys.smart.core.vo.RuleVO;
import com.mjoys.smart.core.vo.TaskDetailResultVO;
import com.mjoys.smart.entity.QualityCheckResponse;
import com.mjoys.smart.entity.RuleCheckResult;
import com.mjoys.smart.entity.RuleCheckResultVo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TaskDetailResultManageService {
    @Resource
    private TaskDetailManageService taskDetailManageService;

    @Resource
    private TaskDetailResultService taskDetailResultService;

    @Resource
    private TaskService taskService;

    @Autowired
    private RuleManageService ruleManageService;
    @Autowired
    private TaskDetailService taskDetailService;

    /**
     * 对于数据重试的质检结果，更新质检状态、保存质检结果
     * @param map 数据追加符合的任务id对应的任务详情id
     * @param ruleCheckResults 数据追加的质检结果集合
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateQcResult(Map<Integer, Long> map, RuleCheckResultVo ruleCheckResults) {
        String triggerQualityRule = this.saveBatchTaskDetailResult(map, ruleCheckResults.getRuleCheckResults());
        Boolean result=taskDetailManageService.updateBatchTaskDetailAdditional(map,BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH,triggerQualityRule, ruleCheckResults.getQcComment());
        if (!result) {
            throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"更新任务详情失败");
        }

        return result;
    }

    /**
     * 对创建质检任务筛选的数据进行处理（更新任务详情的状态，保存质检任务详情结果）
     * @param
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveBatchTaskDetailResult(List<QualityCheckResponse> resultList) {
        log.info("开始保存AI质检任务详情结果并更新AI质检任务详情状态");
        List<TaskDetailEntity> listSuccess = new ArrayList<>();
        List<TaskDetailEntity> listFail = new ArrayList<>();
        List<TaskDetailResultEntity> taskDetailResultEntities = new ArrayList<>();
        resultList.stream().forEach(result -> {
            //创建质检任务详情实例对象
            TaskDetailEntity taskDetailEntity = new TaskDetailEntity()
                    .setId(result.getTaskDetailId())
                    .setTaskId(result.getTaskId());
            //更新任务详情的状态
            if (result.isSuccess()){
                String triggerQualityRule="";
                for (RuleCheckResult ruleCheckResult : result.getResults()){
                    if (!StringUtils.isBlank(triggerQualityRule)){
                        triggerQualityRule=triggerQualityRule+",";
                    }
                    TaskDetailResultEntity taskDetailResultEntity = new TaskDetailResultEntity();
                    taskDetailResultEntity.setTaskId(result.getTaskId())
                            .setTaskDetailId(result.getTaskDetailId())
                            .setQcResultType(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)
                            .setRuleCode(ruleCheckResult.getRuleId())
                            .setRuleDesc(ruleCheckResult.getReason())
                            .setExcRecord(ruleCheckResult.getAbnormalDialog())
                            //TODO改为用户名
                            .setCreatedBy("AI");
                    triggerQualityRule=triggerQualityRule+ruleCheckResult.getRuleId();
                    taskDetailResultEntities.add(taskDetailResultEntity);
                }
                taskDetailEntity.setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)
                        .setTriggerQualityRule(triggerQualityRule)
                        .setAiQcFinishTime(LocalDateTime.now())
                        .setAiQcComment(result.getAiQcComment());
                listSuccess.add(taskDetailEntity);
            }else{
                taskDetailEntity.setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FAIL);
                listFail.add(taskDetailEntity);
            }
        });
        if (!listSuccess.isEmpty()){
            boolean result = taskDetailService.updateBatchById(listSuccess);
            if (!result) {
                throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"更新AI质检执行成功的任务详情数据的状态失败");
            }
            log.info("更新AI质检执行成功的任务详情数据的状态成功");
        }
        if (!listFail.isEmpty()){
            boolean result1 = taskDetailService.updateBatchById(listFail);
            if (!result1){
                throw new BusinessException(CodeEnum.EXCEPTION.getCode(),"更新AI质检执行失败的任务详情数据的状态失败");
            }
            log.info("更新AI质检执行失败的任务详情数据的状态成功");
        }
        if (!taskDetailResultEntities.isEmpty()){
            taskDetailResultService.saveBatch(taskDetailResultEntities);
            log.info("批量保存AI质检结果成功");
        }
        log.info("保存AI质检任务详情结果并更新AI质检任务详情状态结束");
        return true;
    }

    /**
     * 保存某条数据的质检结果
     *
     * @param map
     * @param ruleCheckResults
     * @return
     */
    private String saveBatchTaskDetailResult(Map<Integer, Long> map, List<RuleCheckResult> ruleCheckResults) {
        //根据任务id和任务详情id以及质检结果进行组装任务详情结果集合进行批量存储
        List<TaskDetailResultEntity> resultList = new ArrayList<>();
        String triggerQualityRule="";
        for(Map.Entry<Integer, Long> entry:map.entrySet()){
            Integer taskId = entry.getKey();
            Long taskDetailId = entry.getValue();
            for (RuleCheckResult ruleCheckResult : ruleCheckResults){
                if (!StringUtils.isBlank(triggerQualityRule)){
                    triggerQualityRule=triggerQualityRule+",";
                }
                TaskDetailResultEntity taskDetailResultEntity = new TaskDetailResultEntity();
                taskDetailResultEntity.setTaskId(taskId)
                        .setTaskDetailId(taskDetailId)
                        .setQcResultType(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)
                        .setRuleCode(ruleCheckResult.getRuleId())
                        .setRuleDesc(ruleCheckResult.getReason())
                        .setExcRecord(ruleCheckResult.getAbnormalDialog())
                        .setCreatedBy("AI");
                triggerQualityRule=triggerQualityRule+ruleCheckResult.getRuleId();
                resultList.add(taskDetailResultEntity);
            }
        }
        if (resultList.isEmpty()) {
            return triggerQualityRule;
        }
        taskDetailResultService.saveBatch(resultList);
        return triggerQualityRule;
    }

    public void delByTaskId(Integer id) {
        taskDetailResultService.remove(new LambdaQueryWrapper<TaskDetailResultEntity>()
                .eq(TaskDetailResultEntity::getTaskId, id));
    }

    public List<TaskDetailResultVO> getTaskDetailResult(TaskDetailDTO taskDetailDTO) {
        LambdaQueryWrapper<TaskDetailResultEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailResultEntity>()
                .eq(TaskDetailResultEntity::getTaskDetailId, taskDetailDTO.getId())
                .eq(TaskDetailResultEntity::getQcResultType, taskDetailDTO.getQcType());
        List<TaskDetailResultEntity> list = taskDetailResultService.list(queryWrapper);
        return BeanUtil.copyToList(list, TaskDetailResultVO.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchTaskDetailManualResult(TaskDetailResultRequest taskDetailResultRequest) {
        //详情id
        Long taskDetailId = taskDetailResultRequest.getTaskDetailId();
        //质检总结
        String qcComment = taskDetailResultRequest.getQcComment();
        //质检结果列表
        List<TaskDetailResultDTO> taskDetailResultDTOList = taskDetailResultRequest.getTaskDetailResultDTOList();

        List<TaskDetailResultEntity> list = getTaskDetailResultList(taskDetailResultDTOList, taskDetailId);

        String ruleCodes = "";
        if(!list.isEmpty()){
            //拼接触发质检规则，以顿号分隔
            ruleCodes = list.stream()
                    .map(TaskDetailResultEntity::getRuleCode)
                    .collect(Collectors.joining(","));
        }
        //更新详情表中的人工审核状态及是否人工修改,更新质检总结、触发质检规则、人工审核完成时间
        taskDetailManageService.updateTaskDetailByResult(taskDetailId, taskDetailResultDTOList, qcComment, ruleCodes);

        int taskId = taskDetailService.getById(taskDetailId).getTaskId();
        //如果质检任务对应的所有任务详情都质检完成，则更新任务人工质检状态为已完成，并保存完成时间
        if(!taskDetailManageService.isAllTaskDetailManualFinished(taskId, taskDetailId)){
            taskService.updateTaskById(new TaskDTO().setId(taskId).setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_FINISH).setCrmQcFinishTime(LocalDateTime.now()));
        }
        if (!list.isEmpty()) {
            return taskDetailResultService.saveBatch(list);
        } else {
            return true;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateBatchTaskDetailManualResult(TaskDetailResultRequest taskDetailResultRequest) {
        //详情id
        Long taskDetailId = taskDetailResultRequest.getTaskDetailId();
        //质检总结
        String qcComment = taskDetailResultRequest.getQcComment();
        //质检结果列表
        List<TaskDetailResultDTO> taskDetailResultDTOList = taskDetailResultRequest.getTaskDetailResultDTOList();

        taskDetailResultService.remove(new LambdaQueryWrapper<TaskDetailResultEntity>()
                .eq(TaskDetailResultEntity::getTaskDetailId, taskDetailId)
                .eq(TaskDetailResultEntity::getQcResultType, BusinessConstants.TaskDetailResultConstants.MANUAL_QC_RESULT_TYPE));

        List<TaskDetailResultEntity> list = getTaskDetailResultList(taskDetailResultDTOList, taskDetailId);

        String ruleCodes = "";
        if(!list.isEmpty()){
            //拼接触发质检规则，以顿号分隔
            ruleCodes = list.stream()
                    .map(TaskDetailResultEntity::getRuleCode)
                    .collect(Collectors.joining(","));
        }
        //更新详情表中的人工审核状态及是否人工修改,更新质检总结、触发质检规则、人工审核完成时间
        taskDetailManageService.updateTaskDetailByResult(taskDetailId, taskDetailResultDTOList, qcComment, ruleCodes);

        int taskId = taskDetailService.getById(taskDetailId).getTaskId();
        //如果质检任务对应的所有任务详情都质检完成，则更新任务人工质检状态为已完成，并保存完成时间
        if(!taskDetailManageService.isAllTaskDetailManualFinished(taskId, taskDetailId)){
            taskService.updateTaskById(new TaskDTO().setId(taskId).setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_FINISH).setCrmQcFinishTime(LocalDateTime.now()));
        }
        if (!list.isEmpty()) {
            return taskDetailResultService.saveBatch(list);
        } else {
            return true;
        }
    }

    public List<TaskDetailResultEntity> getTaskDetailResultList(List<TaskDetailResultDTO> taskDetailResultDTOList, Long taskDetailId){
        //拿到详情对应的任务id
        Integer taskId = taskDetailManageService.getTaskDetailById(taskDetailId).getTaskId();

        TaskEntity taskEntity = taskService.getById(taskId);

        List<RuleVO> list = ruleManageService.getRulesByModelId(taskEntity.getModelId());

        if (taskDetailResultDTOList == null || taskDetailResultDTOList.isEmpty()) {
            return new ArrayList<>();
        }

        return taskDetailResultDTOList.stream().map(taskDetailResultDTO -> {
            TaskDetailResultEntity taskDetailResultEntity = new TaskDetailResultEntity();
            for(RuleVO ruleVO : list){
                if(ruleVO.getRuleCode().equals(taskDetailResultDTO.getRuleCode())){
                    taskDetailResultEntity.setRuleDesc(ruleVO.getRuleDesc()).setRuleId(ruleVO.getId());
                    break;
                }
            }
            taskDetailResultEntity.setTaskDetailId(taskDetailId)
                    .setTaskId(taskId)
                    .setRuleCode(taskDetailResultDTO.getRuleCode())
                    .setQcResultType(BusinessConstants.TaskDetailResultConstants.MANUAL_QC_RESULT_TYPE)
                    .setExcRecord(taskDetailResultDTO.getExcRecord())
                    .setComment(taskDetailResultDTO.getComment())
                    //TODO 获取当前用户信息
                    .setCreatedBy("AI");
            return taskDetailResultEntity;
        }).toList();
    }
    public List<TaskDetailResultVO> getRobotResult(List<CallRecordVO> callRecords,List<TaskDetailResultVO> taskDetailResultVOList) {
        List<String> manualContent = callRecords.stream()
                .filter(callRecordVO -> callRecordVO.getRobot() == false)
                .map(callRecordVO -> callRecordVO.getCallContent().replaceAll("\\s+", ""))
                .collect(Collectors.toList());
        List<TaskDetailResultVO> collect = taskDetailResultVOList.stream()
                .filter(taskDetailResultVO -> {
                    for (String manual : manualContent){
                        if (StringUtils.equals(taskDetailResultVO.getExcRecord(), manual)){
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
        return collect;

    }
}
