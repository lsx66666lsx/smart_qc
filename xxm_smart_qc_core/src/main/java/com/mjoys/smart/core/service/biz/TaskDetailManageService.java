package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.dto.TaskDetailResultDTO;
import com.mjoys.smart.core.entity.*;
import com.mjoys.smart.core.service.db.RecordAnalyService;
import com.mjoys.smart.core.service.db.TaskDetailResultService;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.core.service.db.TaskService;
import com.mjoys.smart.core.vo.CallRecordVO;
import com.mjoys.smart.core.vo.TaskDetailResultVO;
import com.mjoys.smart.core.vo.TaskDetailVO;
import com.mjoys.smart.entity.DialContentVo;
import com.mjoys.smart.entity.DialFilePathVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskDetailManageService {
    @Autowired
    private TaskDetailService taskDetailService;

    @Autowired
    private FieldMetadataFeignClient fieldMetadataFeignClient;
    @Resource
    private RecordAnalyService recordAnalyService;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Autowired
    private TaskDetailResultService taskDetailResultService;
    @Autowired
    private ModelManageService modelManageService;
    @Resource
    private TaskService taskService;

    public Page<TaskDetailVO> getTaskDetailList(TaskDetailDTO taskDetailDTO) {
        Page<TaskDetailVO> taskDetailVO = taskDetailService.getTaskDetailList(taskDetailDTO);
        return taskDetailVO;
    }

    public TaskDetailEntity getTaskDetailById(Long id) {
        return taskDetailService.getById(id);
    }

    public String getRecordFileByTaskId(Integer id) {
        return recordAnalyService.getRecordFileByTaskId(id);
    }

    public String getRecordFile(TaskDetailEntity taskDetail) {
        if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.AI_QC_Object)) {
            //根据任务详情中通话记录id去t_dial_result表中查询录音文件存储位置
            DialFilePathVo dialFilePathVo = fieldMetadataFeignClient.queryAiDialRecordFilePath(taskDetail.getResId(), BusinessConstants.SecurityConstants.FROM_IN);
            return dialFilePathVo.getFilePath();
        } else if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_Object)) {
            //根据任务详情中通话记录id去t_crm_call_log表中查询录音文件存储位置
            DialFilePathVo dialFilePathVo = fieldMetadataFeignClient.queryCrmDialRecordFilePath(taskDetail.getResId(), BusinessConstants.SecurityConstants.FROM_IN);
            return dialFilePathVo.getFilePath();
        } else if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)) {
            String recordFilePath = recordAnalyService.getRecordFile(taskDetail.getId());
            if (StringUtils.isBlank(recordFilePath)) {
                log.error("录音文件不存在");
                return "";
            }
            return recordFilePath;
        }
        return "";
    }


    public void delTaskDetailsByTaskId(Integer id) {
        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .eq(TaskDetailEntity::getTaskId, id);
        taskDetailService.remove(queryWrapper);
    }


    @Transactional(rollbackFor = Exception.class)
    public Boolean saveBatch(List<TaskDetailEntity> taskDetailList) {
        boolean success = taskDetailService.saveBatch(taskDetailList);
        return success;
    }


    public Map<Integer, Long> countByQcCrmStatus(List<Integer> taskIds, LocalDateTime startTime, LocalDateTime endTime) {
        List<Map<String, Object>> results = taskDetailService.listMapsByTaskIds(taskIds, startTime, endTime);
        if (results == null || results.isEmpty()) {
            return Collections.emptyMap();
        }
        return convertToStatusCountMap(results);
    }

    public Map<Integer, Long> countQcCrmStatusByTaskId(int taskId) {
        List<Map<String, Object>> results = taskDetailService.countQcCrmStatusByTaskId(taskId);
        if (results == null || results.isEmpty()) {
            return Collections.emptyMap();
        }
        return convertToStatusCountMap(results);
    }

    /**
     * 针对数据追加的任务详情处理
     * qcAiStatus=1,map的任务详情执行失败，qcAiStatus=2，map的任务详情执行成功
     *
     * @param map
     * @return
     */
    public Boolean updateBatchTaskDetailAdditional(Map<Integer, Long> map, Integer qcAiStatus,String triggerQualityRule, String qcComment) {
        List<TaskDetailEntity> taskDetailList = map.entrySet().stream()
                .map(entry -> new TaskDetailEntity()
                        .setId(entry.getValue())
                        .setTaskId(entry.getKey())
                        .setQcAiStatus(qcAiStatus)
                        .setTriggerQualityRule(triggerQualityRule)
                        .setAiQcFinishTime(LocalDateTime.now())
                        .setQcComment(qcComment))
                .collect(Collectors.toList());
        boolean success = taskDetailService.updateBatchById(taskDetailList);
        return success;
    }

    /**
     * 针对数据追加的任务详情处理
     * qcAiStatus=1,map的任务详情执行失败，qcAiStatus=2，map的任务详情执行成功
     * @param
     * @return
     */
    public Boolean updateBatchTaskDetail(Integer taskId, List<Long> taskDetailIds, Integer qcAiStatus) {
        List<TaskDetailEntity> taskDetailList = taskDetailIds.stream()
                .map(taskDetailId -> new TaskDetailEntity()
                        .setId(taskDetailId)
                        .setTaskId(taskId)
                        .setQcAiStatus(qcAiStatus))
                .collect(Collectors.toList());
        boolean success = taskDetailService.updateBatchById(taskDetailList);
        return success;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateBatchFailTaskDetail(Map<Integer, Long> map) {
        List<TaskDetailEntity> taskDetailList = map.entrySet().stream()
                .map(entry -> new TaskDetailEntity()
                        .setId(entry.getValue())
                        .setTaskId(entry.getKey())
                        .setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FAIL))
                .collect(Collectors.toList());
        taskDetailService.updateBatchById(taskDetailList);
    }

    /**
     * 判断某任务下的任务详情是否还存在未完成或已经失败的数据
     * @param taskId
     * @return
     */
    public Boolean getTaskDetailByQCStatus(Integer taskId, Integer qcAiStatus) {
        List<TaskDetailEntity> taskDetailList = taskDetailService.getTaskDetailByQCStatus(taskId, qcAiStatus);
        if (taskDetailList == null || taskDetailList.isEmpty()) {
            return true;
        }
        return false;
    }

    public Integer countByTaskId(Integer taskId) {
        Integer count = taskDetailService.countByTaskId(taskId);
        return count;
    }

    public Map<Integer, Long> countQcAiStatusByTaskId(Integer taskId) {
        List<Map<String, Object>> results = taskDetailService.countQcAiStatusByTaskId(taskId);
        if (results == null || results.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, Long> resultMap = results.stream()
                .collect(Collectors.toMap(
                        map -> (Integer) map.get("qc_ai_status"),
                        map -> {
                            // 获取计数值，不同数据库可能返回不同字段名
                            Object countValue = map.get("count");
                            return ((Number) countValue).longValue();
                        }
                ));
        return resultMap;
    }

    public String getRecordAnalyByCallId(Integer resId) {
        DialContentVo dialContentVo = fieldMetadataFeignClient.queryAiDialContent(resId, BusinessConstants.SecurityConstants.FROM_IN);
        if(dialContentVo==null){
            return "";
        }
        return dialContentVo.getContent();
    }

    public void retry(TaskDetailEntity taskDetail) {
        if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)) {
            RecordAnalyEntity recordAnaly = recordAnalyService.getRecordAnaly(new RecordAnalyEntity()
                    .setTaskId(taskDetail.getTaskId())
                    .setTaskDetailId(taskDetail.getId()));

            rocketMQTemplate.send(RocketmqConstant.RECORD_ANALY_TOPIC,
                    MessageBuilder
                            .withPayload(recordAnaly)
                            .build());
            return;
        }
        HashMap<Integer, Long> map = new HashMap<>();
        map.put(taskDetail.getTaskId(), taskDetail.getId());
        //从任务详情中获取任务id，获取对应的任务信息，
        TaskEntity taskById = taskService.getById(taskDetail.getTaskId());
        //根据任务信息中的模型id获取模型信息中的apikey
        String apiKey = modelManageService.getModelNameById(taskById.getModelId());
        AiSmartDialQcMsg aiSmartQcMsg = new AiSmartDialQcMsg();
        aiSmartQcMsg.setDialId(taskDetail.getResId());
        aiSmartQcMsg.setContent(getRecordAnalyByCallId(taskDetail.getResId()));
        aiSmartQcMsg.setMap(map);
        aiSmartQcMsg.setApiKey(apiKey);
        rocketMQTemplate.send(RocketmqConstant.DIAL_QUALITY_CHECK_TOPIC,
                MessageBuilder
                        .withPayload(aiSmartQcMsg)
                        .build());
    }

    public void updateTaskDetailByResult(List<TaskDetailResultDTO> taskDetailResultDTOList, String qcComment, String triggerQcRules) {
        Long taskDetailId = taskDetailResultDTOList.get(0).getTaskDetailId();
        Integer qcType = taskDetailService.getById(taskDetailId).getQcType();
        LambdaUpdateWrapper<TaskDetailEntity> queryWrapper = new LambdaUpdateWrapper<TaskDetailEntity>()
                .eq(TaskDetailEntity::getId, taskDetailId)
                .set(TaskDetailEntity::getTriggerQualityRule, triggerQcRules)
                .set(TaskDetailEntity::getQcComment, qcComment)
                .set(TaskDetailEntity::getQcCrmStatus, BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH)
                .set(TaskDetailEntity::getCrmQcFinishTime, LocalDateTime.now())
                .set(qcType.equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE), TaskDetailEntity::getIsManualModified,
                        isManualModified(taskDetailResultDTOList, qcComment) ? BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_MODIFY : BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_NOT_MODIFY);
        taskDetailService.update(queryWrapper);
    }
    public boolean isManualModified(List<TaskDetailResultDTO> taskDetailResultDTOList, String qcComment) {
        if(taskDetailResultDTOList.size() != taskDetailResultService.count(new LambdaQueryWrapper<TaskDetailResultEntity>()
                .eq(TaskDetailResultEntity::getTaskDetailId, taskDetailResultDTOList.get(0).getTaskDetailId())
                .eq(TaskDetailResultEntity::getQcResultType, BusinessConstants.TaskDetailResultConstants.AI_QC_RESULT_TYPE))){
            return true;
        }
        TaskDetailEntity taskDetailEntity = taskDetailService.getById(taskDetailResultDTOList.get(0).getTaskDetailId());
        //校验质检总结是否修改
        if(!taskDetailEntity.getQcComment().equals(qcComment)){
            return true;
        }
        for (TaskDetailResultDTO taskDetailResultDTO : taskDetailResultDTOList) {
            if(taskDetailResultDTO.getRuleId() != null){
                return true;
            }
            LambdaUpdateWrapper<TaskDetailResultEntity> queryWrapper = new LambdaUpdateWrapper<TaskDetailResultEntity>()
                    .eq(TaskDetailResultEntity::getTaskDetailId, taskDetailResultDTO.getTaskDetailId())
                    .eq(TaskDetailResultEntity::getQcResultType, BusinessConstants.TaskDetailResultConstants.AI_QC_RESULT_TYPE)
                    .eq(TaskDetailResultEntity::getRuleCode, taskDetailResultDTO.getRuleCode())
                    .eq(TaskDetailResultEntity::getRuleDesc, taskDetailResultDTO.getRuleDesc())
                    .eq(TaskDetailResultEntity::getExcRecord, taskDetailResultDTO.getExcRecord())
                    //TODO 实际情况下，传递的comment字段不为null
                    .eq(taskDetailResultDTO.getComment() != null,TaskDetailResultEntity::getComment, taskDetailResultDTO.getComment());
            if (!taskDetailResultService.exists(queryWrapper)) {
                return true;
            }
        }
        return false;
    }

    public boolean isAllTaskDetailManualFinished(Integer taskId, Long taskDetailId) {
        LambdaQueryWrapper<TaskDetailEntity> queryWrapper = new LambdaQueryWrapper<TaskDetailEntity>()
                .eq(TaskDetailEntity::getTaskId, taskId)
                .eq(TaskDetailEntity::getQcCrmStatus, BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING)
                .ne(TaskDetailEntity::getId,taskDetailId);
        return taskDetailService.exists(queryWrapper);
    }

    private Map<Integer, Long> convertToStatusCountMap(List<Map<String, Object>> resultList) {
        Map<Integer, Long> resultMap = resultList.stream()
                .collect(Collectors.toMap(
                        map -> (Integer) map.get("qc_crm_status"),
                        map -> {
                            // 获取计数值，不同数据库可能返回不同字段名
                            Object countValue = map.get("count");
                            return ((Number) countValue).longValue();
                        }
                ));
        return resultMap;
    }

    public List<CallRecordVO> generateCallRecords(List<CallRecordVO> callRecords, List<TaskDetailResultVO> taskDetailResult) {
        for(TaskDetailResultVO result : taskDetailResult){
            callRecords.stream()
                    .filter(callRecord -> callRecord.getCallContent() != null &&
                            isSimilarContent(callRecord.getCallContent(), result.getExcRecord(), 0.8))
                    .forEach(callRecord -> {
                        callRecord.setRuleCode(callRecord.getRuleCode() != null ?
                                callRecord.getRuleCode() + "、" + result.getRuleCode() : result.getRuleCode());
                        callRecord.setComment(callRecord.getComment() != null ?
                                callRecord.getComment() + "," + result.getComment() : result.getComment());
                    });
        }
        return callRecords;
    }

    /**
     * 判断两个字符串是否相似
     * @param content1 第一个字符串
     * @param content2 第二个字符串
     * @param threshold 相似度阈值(0-1之间)
     * @return 是否相似
     */
    private boolean isSimilarContent(String content1, String content2, double threshold) {
        // 预处理：移除空格和标点
        String clean1 = content1.replaceAll("\\s+", "").trim();
        String clean2 = content2.replaceAll("\\s+", "").trim();

        if(clean1.contains(clean2) || clean2.contains(clean1)){
            return true;
        }
        // 计算相似度
        double similarity = calculateSimilarity(clean1, clean2);
        return similarity >= threshold;
    }

    /**
     * 计算两个字符串的相似度（使用编辑距离）
     */
    private double calculateSimilarity(String str1, String str2) {
        int longerLength = Math.max(str1.length(), str2.length());
        if (longerLength == 0) return 1.0;

        return (longerLength - computeEditDistance(str1, str2)) / (double) longerLength;
    }

    /**
     * 计算编辑距离（Levenshtein Distance）
     */
    private int computeEditDistance(String str1, String str2) {
        int[][] dp = new int[str1.length() + 1][str2.length() + 1];

        for (int i = 0; i <= str1.length(); i++) {
            for (int j = 0; j <= str2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                            dp[i - 1][j - 1] + (str1.charAt(i - 1) == str2.charAt(j - 1) ? 0 : 1)
                    );
                }
            }
        }

        return dp[str1.length()][str2.length()];
    }
}
