package com.mjoys.smart.core.service.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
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
import com.mjoys.smart.utils.FileUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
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
                        .setAiQcComment(qcComment))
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

    public void updateTaskDetailByResult(Long taskDetailId, List<TaskDetailResultDTO> taskDetailResultDTOList, String qcComment, String triggerQcRules) {
        Integer qcType = taskDetailService.getById(taskDetailId).getQcType();
        LambdaUpdateWrapper<TaskDetailEntity> queryWrapper = new LambdaUpdateWrapper<TaskDetailEntity>()
                .eq(TaskDetailEntity::getId, taskDetailId)
                .set(TaskDetailEntity::getTriggerQualityRule, triggerQcRules)
                .set(TaskDetailEntity::getCrmQcComment, qcComment)
                .set(TaskDetailEntity::getQcCrmStatus, BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH)
                .set(TaskDetailEntity::getCrmQcFinishTime, LocalDateTime.now())
                .set(qcType.equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE), TaskDetailEntity::getIsManualModified,
                        isManualModified(taskDetailId, taskDetailResultDTOList, qcComment) ? BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_MODIFY : BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_NOT_MODIFY);
        taskDetailService.update(queryWrapper);
    }
    public boolean isManualModified(Long taskDetailId, List<TaskDetailResultDTO> taskDetailResultDTOList, String qcComment) {
        if(taskDetailResultDTOList.size() != taskDetailResultService.count(new LambdaQueryWrapper<TaskDetailResultEntity>()
                .eq(TaskDetailResultEntity::getTaskDetailId, taskDetailId)
                .eq(TaskDetailResultEntity::getQcResultType, BusinessConstants.TaskDetailResultConstants.AI_QC_RESULT_TYPE))){
            return true;
        }
        TaskDetailEntity taskDetailEntity = taskDetailService.getById(taskDetailId);
        //校验质检总结是否修改
        if (!Objects.equals(taskDetailEntity.getAiQcComment(), qcComment)) {
            return true;
        }
        for (TaskDetailResultDTO taskDetailResultDTO : taskDetailResultDTOList) {
            LambdaUpdateWrapper<TaskDetailResultEntity> queryWrapper = new LambdaUpdateWrapper<TaskDetailResultEntity>()
                    .eq(TaskDetailResultEntity::getTaskDetailId, taskDetailId)
                    .eq(TaskDetailResultEntity::getQcResultType, BusinessConstants.TaskDetailResultConstants.AI_QC_RESULT_TYPE)
                    .eq(TaskDetailResultEntity::getRuleCode, taskDetailResultDTO.getRuleCode())
                    .eq(TaskDetailResultEntity::getExcRecord, taskDetailResultDTO.getExcRecord())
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
                    .filter(callRecord -> callRecord.getCallContent() != null && result.getExcRecord() != null &&
                            isSimilarContent(callRecord.getCallContent(), result.getExcRecord(), 0.9))
                    .forEach(callRecord -> {
                        callRecord.setRuleCode(callRecord.getRuleCode() != null ?
                                callRecord.getRuleCode() + "," + result.getRuleCode() : result.getRuleCode());
                        callRecord.setComment(result.getComment());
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

        if(content1.equals(content2) || content1.contains(content2)){
            return true;
        }
        //如果有箭头，截取箭头后的内容
        if(content2.contains("→")){
            content2 = content2.split("→")[1];
        }
        // 预处理：只保留中文、英文和数字
        String clean1 = content1.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9]", "").trim();
        String clean2 = content2.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9]", "").trim();


        if(clean1.equals(clean2) || clean1.contains(clean2)){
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

    /**
     * 从远程服务器下载文件并返回给前端
     */
    public ResponseEntity<?> downloadAndReturnFile(String filePath, String serviceAddress) {
        try {
            String remoteUrl = "http://" + serviceAddress + filePath;
            URL url = new URL(remoteUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                // 获取文件名
                String filename = Paths.get(filePath).getFileName().toString();
                String encodedFilename = java.net.URLEncoder.encode(filename, java.nio.charset.StandardCharsets.UTF_8.toString())
                        .replaceAll("\\+", "%20");

                // 设置响应头并返回文件流
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_TYPE, FileUtil.getAudioContentType(filePath));
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename);

                InputStreamResource resource = new InputStreamResource(connection.getInputStream());
                return ResponseEntity.ok()
                        .headers(headers)
                        .body(resource);
            } else {
                return ResponseEntity.ok()
                        .body(MessageBeanT.fail("文件暂时不可用，请稍后再试"));
            }
        } catch (Exception e) {
            log.error("获取录音文件失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageBeanT.fail("获取录音文件失败"));
        }
    }
    /**
     * 提取目标字符串后面的路径部分
     * @param originalPath 原始路径
     * @param target 目标分隔字符串（如"/xxm-smart-qc"）
     * @return 目标字符串后面的路径，若未找到目标则返回null
     */
    public String extractAfterTarget(String originalPath, String target) {
        if (originalPath == null || target == null) {
            return null;
        }

        // 查找目标字符串在原始路径中的位置
        int targetIndex = originalPath.indexOf(target);
        if (targetIndex == -1) {
            return null; // 未找到目标
        }

        // 计算目标字符串后面的起始索引（目标长度 + 目标起始位置）
        int startIndex = targetIndex + target.length();

        // 截取从起始索引到末尾的字符串（若起始索引超过路径长度，返回空串）
        if (startIndex >= originalPath.length()) {
            return "";
        }

        return originalPath.substring(startIndex);
    }
}
