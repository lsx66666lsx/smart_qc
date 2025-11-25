package com.mjoys.smart.core.service.biz;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.common.exception.BusinessException;
import com.mjoys.smart.core.config.NumberGeneratorUtil;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.dto.TodayQueryDTO;
import com.mjoys.smart.core.dto.WorkbenchQueryDTO;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.entity.*;
import com.mjoys.smart.core.mapper.RecordAnalyMapper;
import com.mjoys.smart.core.service.db.*;
import com.mjoys.smart.core.vo.TaskQueryVO;
import com.mjoys.smart.core.vo.TaskStatisticVO;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.entity.DialContentVo;
import com.mjoys.smart.entity.DialResultVo;
import com.mjoys.smart.entity.UacUserSmartVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.smart.utils.FileUtil;
import com.mjoys.smart.utils.StringUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
@Slf4j
@Service
public class TaskManageService {
    @Autowired
    private TaskService taskService;
    @Autowired
    private TaskDetailManageService taskDetailManageService;
    @Autowired
    private RecordAnalyMapper recordAnalyMapper;

    @Resource
    private RecordAnalyManageService recordAnalyManageService;

    @Resource
    private TaskConditionGroupManageService taskConditionGroupManageService;

    @Autowired
    private TaskConditionGroupService taskConditionGroupService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    @Autowired
    private TaskDetailService taskDetailService;

    @Autowired
    private ModelService modelService;

    @Autowired
    private TaskDetailResultManageService taskDetailResultManageService;

    @Autowired
    private TaskConditionService taskConditionService;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private RecordAnalyService recordAnalyService;
    @Resource
    private NumberGeneratorUtil numberGeneratorUtil;



    public List<TaskEntity> getTaskInfo(TaskDTO taskDTO) {
        List<TaskEntity> taskEntityList=taskService.getTaskInfo(taskDTO);
        return taskEntityList;
    }

    public boolean updateTaskById(TaskDTO taskDTO) {
        return taskService.updateTaskById(taskDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean delTask(Integer id) throws IOException {
        //根据任务id删除任务详情结果表中的数据
        taskDetailResultManageService.delByTaskId(id);

        //根据任务id删除任务详情表中的数据
        taskDetailManageService.delTaskDetailsByTaskId(id);

        //根据任务id获取对应任务规则组表的id集合
        List<Integer> conditionGroupIds = taskConditionGroupManageService.getConditionGroupsByTaskId(id).stream().map(TaskConditionGroupEntity::getId).toList();

        if(!conditionGroupIds.isEmpty()){
            //根据id集合批量删除任务规则
            taskConditionService.remove(new LambdaQueryWrapper<TaskConditionEntity>().in(TaskConditionEntity::getConditionGroupId, conditionGroupIds));

            //根据id删除任务规则组
            taskConditionGroupService.removeByIds(conditionGroupIds);
        }

        if (taskService.getById(id).getQcObject().equals(BusinessConstants.TaskConstants.UPLOAD_QC_Object)) {
            //根据任务id获取录音文件路径
            String recordFile = taskDetailManageService.getRecordFileByTaskId(id);
            //删除录音文件
            deleteRecordFile(recordFile);
            //删除录音分析表中的数据
            recordAnalyMapper.delete(new LambdaUpdateWrapper<RecordAnalyEntity>().eq(RecordAnalyEntity::getTaskId, id));
        }
        return taskService.removeById(id);
    }

    public TaskEntity getTaskById(Integer id) {
        return taskService.getById(id);
    }

    public boolean stopTask(Integer id, Integer qcType) {
        boolean update = taskService.lambdaUpdate()
                .set(qcType.equals(BusinessConstants.TaskConstants.AI_QC_TYPE), TaskEntity::getAiQcStatus, BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP)
                .set(qcType.equals(BusinessConstants.TaskConstants.MANUAL_QC_TYPE), TaskEntity::getCrmQcStatus, BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_STOP)
                .eq(TaskEntity::getId, id).update();

        TaskEntity task = taskService.getById(id);
        Integer taskQCStatus;
        if (task.getQcType()==BusinessConstants.TaskConstants.AI_QC_TYPE){
            taskQCStatus=BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP;
        }else if (task.getQcType()==BusinessConstants.TaskConstants.MANUAL_QC_TYPE
                &&task.getQcObject()==BusinessConstants.TaskConstants.UPLOAD_QC_Object){
            taskQCStatus=BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_STOP;
        }else {
            taskQCStatus=task.getCrmQcStatus();
        }
        redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP+ id)
                .set(taskQCStatus,
                        BusinessConstants.TaskConstants.TASK_START_STOP_HOUR_TIME,
                        TimeUnit.HOURS);
        return update;
    }

    public void deleteRecordFile(String filePath) throws IOException {
        File recordFile = new File(filePath);
        FileUtils.delete(recordFile);
        // 或者使用 FileUtils.forceDelete(recordFile); // 这个方法更强大，可以删除非空目录
    }

    //查询所有追加并且质检对象是Ai转人工的任务信息
    public List<TaskEntity> getAdditionalTask(Integer qcObject) {
        return taskService.getAdditionalTask(qcObject);
    }

    /**
     * 根据taskQueryDTO分页查询任务列表
     * @param taskDTO
     * @return 符合条件的taskQueryVO集合
     */
    public Page<TaskQueryVO> getTasks(TaskDTO taskDTO) {
        //构造分页对象并设置按更新时间倒序排序
        Page<TaskEntity> page = new Page<>(taskDTO.getPage(), taskDTO.getPageSize());
        page.addOrder(new OrderItem().setColumn("update_time").setAsc(false));
        //根据DTO中的非空字段动态构造查询条件
        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .like(taskDTO.getId() != null, TaskEntity::getId, taskDTO.getId())
                .like(org.apache.commons.lang3.StringUtils.isNotBlank(taskDTO.getTaskDes()), TaskEntity::getTaskDes, taskDTO.getTaskDes())
                .like(org.apache.commons.lang3.StringUtils.isNotBlank(taskDTO.getTaskName()),TaskEntity::getTaskName, taskDTO.getTaskName())
                .eq(taskDTO.getAiQcStatus() != null, TaskEntity::getAiQcStatus, taskDTO.getAiQcStatus())
                .eq(taskDTO.getCrmQcStatus() != null, TaskEntity::getCrmQcStatus, taskDTO.getCrmQcStatus())
                .eq(taskDTO.getUserId() != null, TaskEntity::getUserId, taskDTO.getUserId())
                .eq(taskDTO.getModelId() != null, TaskEntity::getModelId, taskDTO.getModelId())
                .eq(TaskEntity::getQcType, taskDTO.getQcType());

        page = taskService.page(page, queryWrapper);
        List<TaskEntity> records = page.getRecords();
        if (records.isEmpty()) {
            return new Page<>();
        }
        List<UacUserSmartVo> uacUserSmartVos = fieldMetadataFeignClient.queryAllUsers(BusinessConstants.SecurityConstants.FROM_IN);
        //将任务实体转换为VO对象，并补充模型名称和质检统计信息
        List<TaskQueryVO> taskQueryVOList =  records.stream().map(taskEntity -> {
            TaskQueryVO taskQueryVO = new TaskQueryVO();
            //获取模型名称
            String name = modelService.getModelInfo(new ModelEntity().setId(taskEntity.getModelId())).getModelName();

            Integer qcedCount = 0;
            Integer totalCount = 0;
            //获得已质检数和总数
            if(taskDTO.getQcType().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_TYPE)){
                List<Map<String, Object>> results = taskDetailService.countQcCrmStatusByTaskId(taskEntity.getId());
                //将统计结果转换为Map，key为人工质检状态，value为数量
                Map<Integer, Long> collect = results.stream().collect(Collectors.toMap(
                        map -> (Integer)map.get("qc_crm_status"),
                        map -> ((Number)map.get("count")).longValue())
                );
                qcedCount = collect.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L).intValue() ;
                totalCount = collect.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L).intValue() + qcedCount;
            } else {
                //统计该任务下不同AI质检状态的数量
                Map<Integer, Long> collect = taskDetailManageService.countQcAiStatusByTaskId(taskEntity.getId());
                //查询AI质检完成的数量
                qcedCount = collect.getOrDefault(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH, 0L).intValue() ;
                //查询AI质检的数量（没有未开启状态的）
                totalCount = collect.getOrDefault(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING, 0L).intValue()
                        + collect.getOrDefault(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FAIL, 0L).intValue()
                        + qcedCount;
            }
            //计算质检百分比
            if(totalCount > 0){
                BigDecimal percentage = BigDecimal.valueOf((qcedCount.doubleValue() / totalCount.doubleValue()) * 100);
                taskQueryVO.setQcPercent(percentage.setScale(2, RoundingMode.HALF_UP).doubleValue());
            }else {
                taskQueryVO.setQcPercent(0.0);
            }
            //将UserId转换为用户名
            taskQueryVO.setUserName(uacUserSmartVos.stream().filter(uacUserSmartVo -> uacUserSmartVo.getUserId().equals(taskEntity.getUserId())).findFirst().map(UacUserSmartVo::getUsername).orElse(""));
            BeanUtil.copyProperties(taskEntity, taskQueryVO);
            taskQueryVO.setModelName(name);
            taskQueryVO.setQcedCount(qcedCount);
            taskQueryVO.setTotalCount(totalCount);

            return taskQueryVO;
        }).toList();
        Page<TaskQueryVO> pageVO = new Page<>();
        pageVO.setRecords(taskQueryVOList);
        pageVO.setTotal(page.getTotal());
        return pageVO;
    }

    public List<TaskEntity> getTasksByUserId(Integer userId) {
        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getUserId, userId)
                .in(TaskEntity::getCrmQcStatus, 0,1);
        return taskService.list(queryWrapper);
    }

    public Page<TaskEntity> getTasksByUserIdAndQcObject(Integer userId, TodayQueryDTO todayQueryDTO) {
        Page<TaskEntity> page = new Page<>(todayQueryDTO.getPage(), todayQueryDTO.getPageSize());
        page.addOrder(new OrderItem().setColumn("update_time").setAsc(false));
        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getUserId, userId)
                .in(TaskEntity::getCrmQcStatus, 0,1);
        if(todayQueryDTO.getQcObject().equals(BusinessConstants.TaskConstants.AI_QC_Object)){
            queryWrapper.eq(TaskEntity::getQcObject, BusinessConstants.TaskConstants.AI_QC_Object);
        }else {
            queryWrapper.in(TaskEntity::getQcObject, BusinessConstants.TaskConstants.MANUAL_QC_Object,BusinessConstants.TaskConstants.UPLOAD_QC_Object);
        }
        return taskService.page(page, queryWrapper);
    }

    public Page<TaskEntity> getTasksByQuery(WorkbenchQueryDTO workbenchQueryDTO, Integer userId) {
        Page<TaskEntity> page = new Page<>(workbenchQueryDTO.getPage(), workbenchQueryDTO.getPageSize());

        LambdaQueryWrapper<TaskEntity> queryWrapper = new LambdaQueryWrapper<TaskEntity>()
                .eq(TaskEntity::getUserId, userId)
                .and(org.apache.commons.lang3.StringUtils.isNotBlank(workbenchQueryDTO.getQuery()), wrapper ->
                        wrapper.like(TaskEntity::getId, workbenchQueryDTO.getQuery())
                                .or()
                                .like(TaskEntity::getTaskName, workbenchQueryDTO.getQuery()))
                .in(TaskEntity::getCrmQcStatus, workbenchQueryDTO.getTaskType() == 0 ?
                        Arrays.asList(0,1) : Arrays.asList(0,1,2,3));

        return taskService.page(page, queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public Boolean addDialTask(TaskDTO taskDTO, List<ConditionGroup> conditionGroups , String whereSql,Integer count) {
//        System.out.println("添加质检任务的开始时间" + LocalDateTime.now());
        //TODO 待通用底座实现，添加用户信息
        TaskEntity taskEntity = taskDTO.toEntity()
                .setTaskNumber(numberGeneratorUtil.generateSingle(BusinessConstants.TaskConstants.TASK_NUMBER_PRE,BusinessConstants.TaskConstants.TASK_COUNT_PRE))
                .setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_WAIT)
                .setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_WAIT)
                .setUserId(taskDTO.getUserId())
                .setCreatedBy("admin");
        taskService.save(taskEntity);
//        System.out.println("添加质检任务的结束时间" + LocalDateTime.now());
//        System.out.println("保存表达式的开始时间" + LocalDateTime.now());
        //将条件表达式进行保存，并注意进行拼接为字符串
        String callRange=taskConditionGroupManageService.saveConditionGroup(taskEntity,conditionGroups);
        taskEntity.setCallRange(callRange);
        taskService.saveOrUpdate(taskEntity);
//        System.out.println("保存表达式的结束时间" + LocalDateTime.now());
        //获取该表达式筛选的数据集合
        List<DialResultVo> dialResultVos = new ArrayList<>();
        //存储组装好的任务详情
        List<TaskDetailEntity> taskDetailList = new ArrayList<>();
        //判断质检对象
        if (taskEntity.getQcObject().equals(BusinessConstants.TaskConstants.AI_QC_Object)){
//            System.out.println("批量获取AI外呼数据的开始时间" + LocalDateTime.now());
            //分批获取外呼录音信息
            dialResultVos = fieldMetadataFeignClient.queryAiDialResult(whereSql, BusinessConstants.SecurityConstants.FROM_IN);
            taskDetailList = generateDialTaskDetailList(dialResultVos, taskEntity);
//            System.out.println("批量获取AI外呼数据的结束时间" + LocalDateTime.now());
        }else if (taskEntity.getQcObject().equals(BusinessConstants.TaskConstants.MANUAL_QC_Object)){
            dialResultVos = fieldMetadataFeignClient.queryCrmDialResult(whereSql, BusinessConstants.SecurityConstants.FROM_IN);
            taskDetailList = generateDialTaskDetailList(dialResultVos, taskEntity);
        }

//        System.out.println("批量保存AI外呼数据的开始时间" + LocalDateTime.now());
        taskDetailService.saveBatch(taskDetailList);
//        System.out.println("批量保存AI外呼数据的结束时间" + LocalDateTime.now());
        //如果是人工质检，直接返回。
        if (taskEntity.getQcType().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_TYPE)){
            taskEntity.setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
            taskEntity.setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING);
            taskService.saveOrUpdate(taskEntity);
            return true;
        }
//        System.out.println("批量获取AI外呼录音文本的开始时间" + LocalDateTime.now());
        //获取AI质检模型的APIKEY
        ModelEntity modelInfo = modelService.getModelInfo(new ModelEntity().setId(taskEntity.getModelId()));
        //获取话单id集合（后续用来获取每个话单对应的录音文本）
        List<Integer> dialIdList = dialResultVos.stream().map(dialResultVo -> dialResultVo.getId()).collect(Collectors.toList());
        //获取任务详情res_id、id集合
        Map<Integer, Long> taskDetailMap = taskDetailList.stream().collect(Collectors.toMap(TaskDetailEntity::getResId, TaskDetailEntity::getId));
        //rocketmq发送消息的载体
        List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests = new ArrayList<>();

        Integer pageCount=getPageCount(count);
        if (taskEntity.getQcObject().equals(BusinessConstants.TaskConstants.AI_QC_Object)){
            //根据taskDetailIds分批获取Ai转人工的录音文本
            dialBatchQualityCheckRequests = getDialBatchQualityCheckRequests(pageCount, dialIdList, taskEntity, taskDetailMap, modelInfo.getApiKey(),dialBatchQualityCheckRequests);
        }else{
            //TODO根据taskDetailIds批量获取人工外呼录音文本(人工外呼录音文本)
        }
//        System.out.println("批量获取AI外呼录音文本的结束时间" + LocalDateTime.now());
        //发送MQ消息进行
        dialBatchQualityAsyncSend(taskEntity, dialBatchQualityCheckRequests);
//        System.out.println("发送MQ消息的结束时间" + LocalDateTime.now());
        return true;
    }
    @Transactional(rollbackFor = Exception.class)
    public Boolean addUploadTask(TaskDTO taskDTO, List<String> filePathList) {
        //手动上传录音不支持追加数据
        TaskEntity taskEntity = taskDTO.toEntity()
                .setTaskNumber(numberGeneratorUtil.generateSingle(BusinessConstants.TaskConstants.TASK_NUMBER_PRE,BusinessConstants.TaskConstants.TASK_COUNT_PRE))
                .setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_WAIT)
                .setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_WAIT)
                .setUserId(taskDTO.getUserId())
                .setIsAdditional(BusinessConstants.TaskConstants.isNotAdditional)
                .setCreatedBy("admin");
        taskService.save(taskEntity);
        //拼接目标目录，并进行存储，存储完成后删除临时目录对应的文件
        String rootPath = FileUtil.getProjectRootPath(this);
        String sourcePatch=rootPath+File.separator+"file"+File.separator+"upload"+File.separator+taskEntity.getId();
        List<String> sourceFilePathList = FileUtil.temporaryFile(filePathList, sourcePatch);
        if (sourceFilePathList.size()==0){
            throw new BusinessException("上传文件列表为空，无法创建任务");
        }
        //拼接质检任务详情
        List<TaskDetailEntity> taskDetailEntityList = generateUploadTaskDetailList(sourceFilePathList, taskEntity);
        taskDetailService.saveBatch(taskDetailEntityList);
        //拼接录音分析表并保存
        List<RecordAnalyEntity> recordAnalyEntities = recordAnalyManageService.generateRecordAnalyList(taskDetailEntityList, sourceFilePathList);
        recordAnalyService.saveBatch(recordAnalyEntities);
        this.recordBatchAnalyAsyncSend(taskEntity,recordAnalyEntities);
        return true;
    }

    private Integer getPageCount(Integer count) {
        return (int) Math.ceil((double) count / BusinessConstants.TaskDetailConstants.TASK_DETAIL_QUERY_BATCH_COUNT);
    }

    public List<DialBatchQualityCheckRequest> getDialBatchQualityCheckRequests(Integer pageCount,List<Integer> dialIdList, TaskEntity taskEntity, Map<Integer, Long> taskDetailMap, String apiKey,List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests) {
        for (int i = 0; i < pageCount; i++){
            //分批获取录音文本
            int fromIndex = i * BusinessConstants.TaskDetailConstants.TASK_DETAIL_QUERY_BATCH_COUNT;
            int toIndex = Math.min(fromIndex + BusinessConstants.TaskDetailConstants.TASK_DETAIL_QUERY_BATCH_COUNT, dialIdList.size());
            List<Integer> integers = dialIdList.subList(fromIndex, toIndex);
            List<DialContentVo> dialContentVos = fieldMetadataFeignClient.queryBatchAiDialContent(integers, 0,
                    BusinessConstants.TaskDetailConstants.TASK_DETAIL_QUERY_BATCH_COUNT,
                    BusinessConstants.SecurityConstants.FROM_IN);
//            System.out.println("处理第"+i+"批次的开始时间" + LocalDateTime.now());
            //根据话单id找到对应的任务详情id
            dialContentVos.stream().forEach(dialContentVo -> {
                Long taskDetailId = taskDetailMap.get(dialContentVo.getDialId());
                DialBatchQualityCheckRequest dialBatchQualityCheckRequest = new DialBatchQualityCheckRequest().setTaskId(taskEntity.getId())
                        .setTaskDetailId(taskDetailId)
                        .setDialContentVo(dialContentVo)
                        .setApiKey(apiKey);
                dialBatchQualityCheckRequests.add(dialBatchQualityCheckRequest);
            });
//            System.out.println("处理第"+i+"批次的结束时间" + LocalDateTime.now());
        }
        return dialBatchQualityCheckRequests;
    }

    public List<TaskDetailEntity> generateDialTaskDetailList(List<DialResultVo> dialResultVos, TaskEntity taskEntity) {
        List<TaskDetailEntity> taskDetailList = new ArrayList<>();
        dialResultVos.stream().forEach(dialResultVo -> {
            //TODO 待通用底座实现，添加用户信息
            TaskDetailEntity taskDetailEntity = new TaskDetailEntity().setTaskId(taskEntity.getId())
                    .setResId(dialResultVo.getId())
                    .setCustReceiver(dialResultVo.getCustReceiver()==null?"":dialResultVo.getCustReceiver())
                    .setCreatedBy("admin")
                    .setQcCrmStatus(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING)
                    .setQcType(taskEntity.getQcType())
                    .setQcObject(taskEntity.getQcObject());
            if(taskEntity.getQcType().equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)){
                taskDetailEntity.setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING)
                        .setIsManualModified(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_NOT_MODIFY);
            }
            taskDetailList.add(taskDetailEntity);
        });
        return taskDetailList;
    }
    public List<TaskDetailEntity> generateUploadTaskDetailList(List<String> filePathList, TaskEntity taskEntity){
        List<TaskDetailEntity> taskDetailList = new ArrayList<>();
        for (int i=0;i<filePathList.size();i++){
            TaskDetailEntity taskDetailEntity = new TaskDetailEntity()
                    .setTaskId(taskEntity.getId())
                    .setQcCrmStatus(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING)
                    .setCreatedBy("admin")
                    .setQcType(taskEntity.getQcType())
                    .setQcObject(taskEntity.getQcObject());
            if (taskEntity.getQcType().equals(BusinessConstants.TaskDetailConstants.AI_QC_TYPE)){
                taskDetailEntity.setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_RUNNING)
                        .setIsManualModified(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_NOT_MODIFY);
            }
            taskDetailList.add(taskDetailEntity);
        }
        return taskDetailList;
    }

    public TaskEntity getTasksByName(String taskName) {
        QueryWrapper<TaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_name", taskName);
        return taskService.getOne(queryWrapper);
    }

    /**
     * 查看任务的状态开启还是暂停
     * @param taskId
     * @return
     */
    public Boolean taskStartStop(Integer taskId) {
        RBucket<Integer> bucket = redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP + taskId);
        Integer taskQCStatus = bucket.get();
        TaskEntity task = taskService.getById(taskId);
        if (taskQCStatus == null){
            Integer qcStatus;
            if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
                qcStatus = task.getAiQcStatus();
            }else {
                qcStatus = task.getCrmQcStatus();
            }

            redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP + taskId).
                    set(qcStatus,
                    BusinessConstants.TaskConstants.TASK_START_STOP_HOUR_TIME,
                    TimeUnit.HOURS);
            taskQCStatus=qcStatus;
        }
        if (task.getQcType()==BusinessConstants.TaskConstants.AI_QC_TYPE&&taskQCStatus==BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP){
            return false;
        }else if (task.getQcType()==BusinessConstants.TaskConstants.MANUAL_QC_TYPE
                &&taskQCStatus==BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_STOP
                &&task.getQcObject()==BusinessConstants.TaskConstants.UPLOAD_QC_Object){
            return false;
        }
        return true;
    }

    public void updateBatchTask(List<Integer> aiQcTaskIdAndQCStatus,Integer qcStatus,LocalDateTime aiQcFinishTime) {
        Boolean b = taskService.updateBatchTask(aiQcTaskIdAndQCStatus, qcStatus,aiQcFinishTime);
        if (!b){
            log.error("更新任务状态失败");
        }
    }

    public Boolean startTask(Integer taskId) {
        TaskEntity task = taskService.getById(taskId);
        List<TaskDetailEntity> taskDetailByQCStatus = taskDetailService.getTaskDetailByQCStatus(taskId, BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH);
        List<Integer> resIdList = taskDetailByQCStatus.stream().map(taskDetailEntity -> taskDetailEntity.getResId()).collect(Collectors.toList());

        //rocketmq发送消息的载体
        List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests = new ArrayList<>();
        if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
            redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP + taskId).setIfExists(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
            //获取该任务使用的模型信息
            ModelEntity modelInfo = modelService.getModelInfo(new ModelEntity().setId(task.getModelId()));
            if (task.getQcObject().equals(BusinessConstants.TaskDetailConstants.AI_QC_Object)){
                //AI外呼和人工外呼统一处理
                Integer pageCount = getPageCount(resIdList.size());
                //获取任务详情res_id、id集合
                Map<Integer, Long> taskDetailMap = taskDetailByQCStatus.stream().collect(Collectors.toMap(TaskDetailEntity::getResId, TaskDetailEntity::getId));
                dialBatchQualityCheckRequests = getDialBatchQualityCheckRequests(pageCount, resIdList, task, taskDetailMap,modelInfo.getApiKey(),  dialBatchQualityCheckRequests);
                //发送MQ消息进行
                dialBatchQualityAsyncSend(task, dialBatchQualityCheckRequests);
                return true;
            }else if (task.getQcObject().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_Object)){
                //TODO根据taskDetailIds批量获取人工外呼录音文本(人工外呼录音文本)
            }

        }else if (task.getQcType().equals(BusinessConstants.TaskDetailConstants.MANUAL_QC_TYPE)){
            redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP + taskId).setIfExists(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING);
            //人工质检，对于AI外呼和人工外呼不需要进行操作
            if (!task.getQcObject().equals(BusinessConstants.TaskDetailConstants.UPLOAD_QC_Object)){
                return true;
            }
        }
        List<Long> taskDetailList = taskDetailByQCStatus.stream().map(taskDetailEntity -> taskDetailEntity.getId()).collect(Collectors.toList());
        //不管是AI质检还是人工质检，都需要调用
        //使用taskDetailList查询质检任务录音
        List<RecordAnalyEntity> recordAnalyList = recordAnalyManageService.getRecordByDetailId(taskDetailList);
        //发送MQ消息进行ASR分析和智能质检
        this.recordBatchAnalyAsyncSend(task, recordAnalyList);
        log.info("启动质检任务{}成功", task.getTaskName());
        return true;
    }

    private void dialBatchQualityAsyncSend(TaskEntity task, List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests) {
//        System.out.println(dialBatchQualityCheckRequests.toString().getBytes(StandardCharsets.UTF_8).length);
        String compress = StringUtils.compress(JSON.toJSONString(dialBatchQualityCheckRequests));
//        System.out.println(compress.getBytes(StandardCharsets.UTF_8).length);

        rocketMQTemplate.asyncSend(RocketmqConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC, compress, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                task.setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
                task.setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING);
                taskService.saveOrUpdate(task);
                redissonClient.getBucket(BusinessConstants.TaskConstants.TASK_START_STOP + task.getId()).
                        set(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING,
                                BusinessConstants.TaskConstants.TASK_START_STOP_HOUR_TIME,
                                TimeUnit.HOURS);
                log.info("发送质检任务{}消息成功", task.getTaskName());
            }

            @Override
            public void onException(Throwable throwable) {
                log.error("发送质检任务{}消息失败",task.getTaskName());
            }
        });
    }

    private void recordBatchAnalyAsyncSend(TaskEntity task, List<RecordAnalyEntity> recordAnalyEntities) {
        rocketMQTemplate.asyncSend(RocketmqConstant.RECORD_BATCH_ANALY_TOPIC,recordAnalyEntities,new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                if (task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
                    task.setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING);
                }
                task.setCrmQcStatus(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING);
                taskService.saveOrUpdate(task);
                log.info("任务{}向{}发送消息成功",task.getId(),RocketmqConstant.RECORD_BATCH_ANALY_TOPIC);
            }

            @Override
            public void onException(Throwable throwable) {
                log.info("任务{}向{}发送消息失败",task.getId(),RocketmqConstant.RECORD_BATCH_ANALY_TOPIC);
            }
        });
    }

    public TaskStatisticVO getStatistic(TaskEntity task) {
        TaskStatisticVO taskStatisticVO = new TaskStatisticVO();

        Map<Integer, Long> aiMap = taskDetailManageService.countQcAiStatusByTaskId(task.getId());
        Map<Integer, Long> manualMap = taskDetailManageService.countQcCrmStatusByTaskId(task.getId());

        Long aiQcCount = aiMap.getOrDefault(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH, 0L);
        Long manualQcCount = manualMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_FINISH, 0L);
        Long total = manualMap.getOrDefault(BusinessConstants.TaskDetailConstants.MANUAL_QC_STATUS_RUNNING, 0L) + manualQcCount;

        taskStatisticVO.setAiCheckedCount(aiQcCount.intValue());
        taskStatisticVO.setManualCheckedCount(manualQcCount.intValue());
        taskStatisticVO.setTotal(total.intValue());
        taskStatisticVO.setModelName(modelService.getById(task.getModelId()).getModelName());

        //将UserId转换为用户名
        List<UacUserSmartVo> uacUserSmartVos = fieldMetadataFeignClient.queryAllUsers(BusinessConstants.SecurityConstants.FROM_IN);
        taskStatisticVO.setUserName(uacUserSmartVos.stream().filter(uacUserSmartVo -> uacUserSmartVo.getUserId().equals(task.getUserId())).findFirst().map(UacUserSmartVo::getUsername).orElse(""));

        if(total > 0){
             BigDecimal aiQcRate = BigDecimal.valueOf((aiQcCount.doubleValue() / total) * 100);
             BigDecimal manualQcRate = BigDecimal.valueOf((manualQcCount.doubleValue() / total) * 100);
             taskStatisticVO.setAiQcRate(aiQcRate.setScale(2, RoundingMode.HALF_UP).doubleValue());
             taskStatisticVO.setManualQcRate(manualQcRate.setScale(2, RoundingMode.HALF_UP).doubleValue());
        } else {
            taskStatisticVO.setAiQcRate(0.0);
            taskStatisticVO.setManualQcRate(0.0);
        }
        return taskStatisticVO;
    }

    public List<TaskEntity> getTaskByTaskIdList(List<Integer> taskIds) {
        List<TaskEntity> taskByTaskIdList = taskService.getTaskByTaskIdList(taskIds);
        return taskByTaskIdList;
    }
}
