package com.mjoys.smart.core.controller;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.TaskDetailDTO;
import com.mjoys.smart.core.dto.request.TaskDetailResultRequest;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.RecordAnalyManageService;
import com.mjoys.smart.core.service.biz.TaskDetailManageService;
import com.mjoys.smart.core.service.biz.TaskDetailResultManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.vo.CallRecordVO;
import com.mjoys.smart.core.vo.TaskDetailResultResponse;
import com.mjoys.smart.core.vo.TaskDetailResultVO;
import com.mjoys.smart.core.vo.TaskDetailVO;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.smart.utils.FileUtil;
import com.mjoys.smart.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;



@RestController
@RequestMapping("/taskDetailManage")
@Slf4j
public class TaskDetailManageController {
    @Autowired
    private TaskDetailManageService taskDetailManageService;

    @Autowired
    private RecordAnalyManageService recordAnalyManageService;

    @Autowired
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    @Autowired
    private TaskDetailResultManageService taskDetailResultManageService;
    @Autowired
    private TaskManageService taskManageService;

    @Value("${record.file.uploadPath}")
    private String uploadPath;

    /**
     * 分页查询任务详情列表
     * @param taskDetailDTO
     * @return
     */
    @PostMapping("/getTaskDetailList")
    public MessageBeanT getTaskDetailList(@RequestBody TaskDetailDTO taskDetailDTO){
        if(taskDetailDTO.getTaskId() == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        if(taskDetailDTO.getQcType() == null){
            log.error("质检类型不能为空");
            return MessageBeanT.fail("质检类型不能为空");
        }
        if(taskDetailDTO.getQcObject() == null){
            log.error("质检对象不能为空");
            return MessageBeanT.fail("质检对象不能为空");
        }
        Page<TaskDetailVO> taskDetailVO = taskDetailManageService.getTaskDetailList(taskDetailDTO);
        if(taskDetailVO.getRecords().isEmpty()){
            return MessageBeanT.noData();
        }
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "获取任务详情列表成功", taskDetailVO.getRecords(), taskDetailVO.getTotal());
    }


    /**
     * 查询某任务详情的录音文件路径地址
     */
    @GetMapping("/getRecordFilePath")
    public MessageBeanT getRecordFilePath(@RequestParam("id") Long id) {
        //清除的字段目录
        String target = "/xxm-smart-qc"+uploadPath;
        //获取手动上传录音文件的接口路径
        String interfacePath = "/xxm_smart_qc/taskDetailManage/getRecordFileByUpload";
        try {
            if (id == null) {
                log.error("任务详情id不能为空");
                return MessageBeanT.fail("任务详情id不能为空");
            }

            TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(id);
            if (taskDetail == null) {
                log.error("任务详情不存在");
                return MessageBeanT.fail("任务详情不存在");
            }

            String recordFilePath = taskDetailManageService.getRecordFile(taskDetail);
            if (org.apache.commons.lang3.StringUtils.isBlank(recordFilePath)) {
                return MessageBeanT.noData();
            }
            // 根据质检对象类型处理文件路径
            if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.AI_QC_Object)) {
                // AI外呼：拼接/sound前缀
                recordFilePath = File.separator +  "sound" + File.separator + recordFilePath;
                return MessageBeanT.success(recordFilePath);
            } else if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_Object)) {
                // 人工外呼：直接使用原路径
                recordFilePath = File.separator + recordFilePath;
                return MessageBeanT.success(recordFilePath);
            } else if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)) {
                String result = StringUtils.extractAfterTarget(recordFilePath, target);
                result=interfacePath+"?"+"filepath"+"="+result;
                return MessageBeanT.success(result);
            } else {
                log.error("不支持的质检对象类型");
                return MessageBeanT.fail("不支持的质检对象类型");
            }
        } catch (Exception e) {
            log.error("获取录音文件地址失败", e);
            return MessageBeanT.fail("获取录音文件地址失败");
        }
    }

    /**
     * 获取手动上传录音的录音文件
     */
    @GetMapping("/getRecordFileByUpload")
    public ResponseEntity<?> getRecordFileByUpload(@RequestParam("filepath") String filepath) throws MalformedURLException, UnsupportedEncodingException {

        if (filepath == null) {
            log.error("文件路径为空");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(MessageBeanT.fail("文件路径为空"));
        }
        filepath= FileUtil.getProjectRootPath(this)+uploadPath+filepath;
        // 手动上传：使用现有逻辑返回本地文件
        Path path = Paths.get(filepath);
        Resource resource = new UrlResource(path.toUri());

        if (resource.exists()) {
            String filename = path.getFileName().toString();
            // 使用UTF-8编码文件名，避免中文文件名乱码问题
            String encodedFilename = java.net.URLEncoder.encode(filename, java.nio.charset.StandardCharsets.UTF_8.toString())
                    .replaceAll("\\+", "%20");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, FileUtil.getAudioContentType(filepath))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename)
                    .body(resource);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(MessageBeanT.fail("文件不存在"));
        }
    }

    /**
     * 任务详情的重试按钮
     */
    @GetMapping("/retry")
    public MessageBeanT retry(@RequestParam("id") Long id){
        if (id == null){
            log.error("任务详情id不能为空");
            return MessageBeanT.fail("任务详情id不能为空");
        }
        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(id);
        if( taskDetail== null|| taskDetail.getQcAiStatus().equals(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)){
            log.error("该任务详情已完成，不可重试");
            return MessageBeanT.fail("该任务详情已完成，不可重试");
        }
        TaskEntity taskById = taskManageService.getTaskById(taskDetail.getTaskId());
        if (taskById == null|| taskById.getAiQcStatus().equals(BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP)){
            log.error("暂停的质检任务不支持进行重试操作");
            return MessageBeanT.fail("暂停的质检任务不支持进行重试操作");
        }
        //TODO 等通用底座完成，修改用户信息
        log.info("{}对任务{}中的任务详情{}进行重试操作","admin",taskDetail.getTaskId(),taskDetail.getId());
        taskDetailManageService.retry(taskDetail);
        log.info("{}对任务{}中的任务详情{}进行重试操作完成","admin",taskDetail.getTaskId(),taskDetail.getId());
        return MessageBeanT.success();
    }

    /**
     * 任务详情的批量重试按钮
     */
    @PostMapping("/retryBatch")
    public MessageBeanT retryBatch(@RequestBody TaskDetailDTO taskDetailDTO){
        return MessageBeanT.success();
    }

    /**
     * 查询某任务详情的录音对话分析
     */
    @GetMapping("/getRecordAnaly")
    public MessageBeanT getRecordAnaly(@RequestParam("id") Integer id){
        if(id == null){
            log.error("任务详情id不能为空");
            return MessageBeanT.fail("任务详情id不能为空");
        }
        //根据id查询任务详情
        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(id.longValue());
        if( taskDetail== null){
            log.error("任务详情不存在");
            return MessageBeanT.fail("任务详情不存在");
        }
        String recordAnalyContent = null;
        if(taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.AI_QC_Object)){
            recordAnalyContent = taskDetailManageService.getRecordAnalyByCallId(taskDetail.getResId());
        } else if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_Object)){
            // TODO 获取人工外呼录音分析内容

        } else if(taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)){
            recordAnalyContent = recordAnalyManageService.getRecordAnaly(taskDetail.getId(),taskDetail.getTaskId());
        } else {
            log.error("质检对象不支持");
            return MessageBeanT.fail("质检对象不支持");
        }
        if(org.apache.commons.lang3.StringUtils.isBlank(recordAnalyContent)){
            log.error("录音对话分析内容为空");
            return MessageBeanT.noData();
        }
        List<CallRecordVO> callRecords = JSON.parseObject(recordAnalyContent, new TypeReference<List<CallRecordVO>>() {});

        if(taskDetail.getQcCrmStatus().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH)){
            //查询人工质检结果
            List<TaskDetailResultVO> manualTaskDetailResult = taskDetailResultManageService.getTaskDetailResult(new TaskDetailDTO().setId(taskDetail.getId()).setQcType(BusinessConstants.TaskDetailConstants.MANUAL_QC_TYPE));
            if(!manualTaskDetailResult.isEmpty()){
                callRecords = taskDetailManageService.generateCallRecords(callRecords, manualTaskDetailResult);
            }
        }else if(taskDetail.getQcType().equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE) && taskDetail.getQcAiStatus().equals(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)){
            //查询AI质检结果
            List<TaskDetailResultVO> aiTaskDetailResult = taskDetailResultManageService.getTaskDetailResult(new TaskDetailDTO().setId(taskDetail.getId()).setQcType(BusinessConstants.TaskDetailResultConstants.AI_QC_RESULT_TYPE));
            if(!aiTaskDetailResult.isEmpty()){
                callRecords = taskDetailManageService.generateCallRecords(callRecords, aiTaskDetailResult);
            }
        }
        return MessageBeanT.success(callRecords);
    }
    /**
     * 查询某任务详情的质检结果
     */
    @PostMapping("/getTaskDetailResult")
    public MessageBeanT getTaskDetailResult(@RequestBody TaskDetailDTO taskDetailDTO){
        if(taskDetailDTO.getId() == null){
            log.error("任务详情id不能为空");
            return MessageBeanT.fail("任务详情id不能为空");
        }
        if(taskDetailDTO.getQcType() == null){
            log.error("质检类型不能为空");
            return MessageBeanT.fail("质检类型不能为空");
        }
        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(taskDetailDTO.getId());
        if( taskDetail== null){
            log.error("任务详情不存在");
            return MessageBeanT.fail("任务详情不存在");
        }
        List<TaskDetailResultVO> taskDetailResultVOList = taskDetailResultManageService.getTaskDetailResult(taskDetailDTO);
        if(taskDetailResultVOList==null||taskDetailResultVOList.size()==0){
            return MessageBeanT.noData();
        }
        //获取录音对话分析内容，并映射为实体类集合（人工对话）
        if (taskDetailDTO.getQcType()==BusinessConstants.TaskDetailConstants.AI_QC_TYPE){
            String recordAnalyContent=null;
            if(taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.AI_QC_Object)){
                recordAnalyContent = taskDetailManageService.getRecordAnalyByCallId(taskDetail.getResId());
            } else if (taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_Object)){
                // TODO 获取人工外呼录音分析内容

            } else if(taskDetail.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)){
                recordAnalyContent = recordAnalyManageService.getRecordAnaly(taskDetail.getId(),taskDetail.getTaskId());
            }else {
                log.error("质检对象不支持");
                return MessageBeanT.fail("质检对象不支持");
            }
            //因为话单的录音文本查询是重复的，所以可能获取为null，待manage和上最新的版本后，这里可以删除
            if(recordAnalyContent== null){
                return MessageBeanT.noData();
            }
            //过滤获取机器人部分的质检结果
            List<CallRecordVO> callRecords = JSON.parseObject(recordAnalyContent, new TypeReference<List<CallRecordVO>>() {});
            taskDetailResultVOList=taskDetailResultManageService.getRobotResult(callRecords,taskDetailResultVOList);
        }
        //查询质检总结
        String summary = "";
        if(taskDetailDTO.getQcType().equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)){
            summary = taskDetailManageService.getTaskDetailById(taskDetailDTO.getId()).getAiQcComment();
        } else if(taskDetailDTO.getQcType().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_TYPE)){
            summary = taskDetailManageService.getTaskDetailById(taskDetailDTO.getId()).getCrmQcComment();
        }else {
            log.error("质检类型不支持");
            return MessageBeanT.fail("质检类型不支持");
        }
        return MessageBeanT.success(new TaskDetailResultResponse().setTaskDetailResultVOList(taskDetailResultVOList).setSummary(summary));
    }

    /**
     * 保存某任务详情的人工审核结果
     */
    @PostMapping("/saveResult")
    public MessageBeanT saveResult(@RequestBody TaskDetailResultRequest taskDetailResultRequest){
        Long taskDetailId = taskDetailResultRequest.getTaskDetailId();
        if( taskDetailId== null){
            log.error("任务详情id不能为空");
            return MessageBeanT.fail("任务详情id不能为空");
        }
        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(taskDetailId);
        if( taskDetail== null){
            log.error("任务详情不存在");
            return MessageBeanT.fail("任务详情不存在");
        }
        if(taskDetail.getQcType().equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE) && !taskDetail.getQcAiStatus().equals(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)){
            log.error("任务详情AI质检未完成，请在完成AI质检后重试");
            return MessageBeanT.fail("任务详情AI质检未完成，请在完成AI质检后重试");
        }

        log.info("{}保存任务详情{}的人工审核结果","admin", taskDetailId);
        if(!taskDetailResultManageService.saveBatchTaskDetailManualResult(taskDetailResultRequest)){
             log.error("保存任务详情人工审核结果失败");
            return MessageBeanT.fail("保存任务详情人工审核结果失败");
        }
        log.info("{}保存任务详情{}的人工审核结果完成","admin", taskDetailId);
        return MessageBeanT.success();
    }
    /**
     * 更新某任务详情的人工审核结果
     */
    @PostMapping("/updateResult")
    public MessageBeanT updateResult(@RequestBody TaskDetailResultRequest taskDetailResultRequest){
        Long taskDetailId = taskDetailResultRequest.getTaskDetailId();
        if( taskDetailId== null){
            log.error("任务详情id不能为空");
            return MessageBeanT.fail("任务详情id不能为空");
        }

        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(taskDetailId);
        if( taskDetail== null){
            log.error("任务详情不存在");
            return MessageBeanT.fail("任务详情不存在");
        }

        log.info("{}更新任务详情{}的人工审核结果","admin", taskDetailId);
        if(!taskDetailResultManageService.updateBatchTaskDetailManualResult(taskDetailResultRequest)){
            log.error("更新任务详情人工审核结果失败");
            return MessageBeanT.fail("更新任务详情人工审核结果失败");
        }
        log.info("{}更新任务详情{}的人工审核结果完成","admin", taskDetailId);
        return MessageBeanT.success();
    }
    /**
     * 根据某个id查询详情数据
     */
    @GetMapping("/getTaskDetailById")
    public MessageBeanT getTaskDetailById(@RequestParam("id") Long id){
        TaskDetailEntity taskDetail = taskDetailManageService.getTaskDetailById(id);
        if(taskDetail == null){
            log.error("任务详情不存在");
            return MessageBeanT.fail("任务详情不存在");
        }
        return MessageBeanT.success(BeanUtil.copyProperties(taskDetail, TaskDetailVO.class));
    }
}
