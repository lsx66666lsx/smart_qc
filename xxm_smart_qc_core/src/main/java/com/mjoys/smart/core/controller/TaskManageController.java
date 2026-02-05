package com.mjoys.smart.core.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.generator.IFill;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.config.auth.CurrentUser;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.dto.request.SmartQCTaskRequest;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.FieldMetadataManageService;
import com.mjoys.smart.core.service.biz.ModelManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.biz.UserInfoService;
import com.mjoys.smart.core.vo.TaskQueryVO;
import com.mjoys.smart.core.vo.TaskStatisticVO;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.uac.common.pojo.PreUacUser;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/taskManage")
@Slf4j
public class TaskManageController {
    @Autowired
    private TaskManageService taskManageService;

    @Resource
    private ModelManageService modelManageService;

    @Resource
    private FieldMetadataManageService fieldMetadataManageService;

    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    @Resource
    private UserInfoService  userInfoService;
    /**
     * 编辑质检任务
     */
    @PostMapping("/updateTask")
    public MessageBeanT updateTask(@RequestBody TaskDTO taskDTO,
                                   @CurrentUser PreUacUser user){
        if(taskDTO.getId() == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        if(taskDTO.getTaskName() ==null){
            log.error("任务名称不能为空");
            return MessageBeanT.fail("任务名称不能为空");
        }
        if(taskDTO.getUserId() == null){
            log.error("审核员不能为空");
        }
        if(taskManageService.getTaskById(taskDTO.getId()) == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        TaskEntity task = taskManageService.getTasksByName(taskDTO.getTaskName());
        if(task !=null && (!task.getId().equals(taskDTO.getId()))){
            log.error("任务名称已存在");
            return MessageBeanT.fail("任务名称已存在");
        }
        log.info("开始编辑质检任务{}",taskDTO.getId());
        boolean result = taskManageService.updateTaskById(taskDTO);
        log.info("用户：{} 对id为{}的任务编辑{}", user.getUser(), taskDTO.getId(), result?"成功":"失败");
        return result? MessageBeanT.success() : MessageBeanT.fail("更新任务失败");
    }
    /**
     * 删除质检任务
     */
    @GetMapping("/delTask")
    public MessageBeanT delTask(@RequestParam("id") Integer id,
                                @CurrentUser PreUacUser user) throws IOException {
        if(id == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        TaskEntity task = taskManageService.getTaskById(id);
        if(task == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        if(task.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE) && task.getAiQcStatus() == BusinessConstants.TaskConstants.AI_TASK_STATUS_RUNNING){
            log.error("任务正在AI质检中,请先将任务暂停");
            return MessageBeanT.fail("任务正在AI质检中，请先将任务暂停");
        }
        if(task.getQcType().equals(BusinessConstants.TaskConstants.MANUAL_QC_TYPE) && task.getCrmQcStatus() == BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_RUNNING){
            log.error("任务正在人工质检中,请先将任务暂停");
            return MessageBeanT.fail("任务正在人工质检中，请先将任务暂停");
        }
        log.info("开始删除id为{}的任务", id);
        boolean result = taskManageService.delTask(id);
        log.info("用户：{} 对id为{}的任务", user.getUser(), id);
        return  result? MessageBeanT.success() : MessageBeanT.fail("删除任务失败");
    }
    /**
     * 暂停质检任务
     */
    @GetMapping("/stopTask")
    public MessageBeanT stopTask(@RequestParam("id") Integer id,
                                 @CurrentUser PreUacUser user){
        if(id == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        TaskEntity taskById = taskManageService.getTaskById(id);
        if( taskById== null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        Integer qcType = taskById.getQcType();
        if (qcType.equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
            if (taskById.getAiQcStatus().equals(BusinessConstants.TaskConstants.AI_TASK_STATUS_FINISH)){
                log.error("任务已完成，无需暂停");
                return MessageBeanT.fail("任务已完成，无需暂停");
            }else if (taskById.getAiQcStatus().equals(BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP)){
                log.error("AI质检任务已暂停");
                return MessageBeanT.fail("AI质检任务已暂停");
            }
        }else if (qcType.equals(BusinessConstants.TaskConstants.MANUAL_QC_TYPE)) {
            if (taskById.getCrmQcStatus().equals(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_STOP)) {
                log.error("人工质检任务已暂停");
                return MessageBeanT.fail("人工质检任务已暂停");
            }else if (taskById.getQcObject().equals(BusinessConstants.TaskConstants.AI_QC_Object)||taskById.getQcObject().equals(BusinessConstants.TaskConstants.MANUAL_QC_Object)){
                log.error("该质检对象的人工质检任务不允许暂停");
                return MessageBeanT.fail("该质检对象的人工质检任务不允许暂停");
            }
        }
        log.info("开始暂停id为{}的任务", id);
        boolean result = taskManageService.stopTask(id, qcType);
        log.info("用户：{} 对id为{}的任务暂停{}", user.getUser(), id, result?"成功":"失败");
        return  result? MessageBeanT.success("暂停任务成功") : MessageBeanT.fail("暂停任务失败");
    }
    @GetMapping("/startTask")
    public MessageBeanT startTask(@RequestParam("id") Integer taskId,
                                  @CurrentUser PreUacUser user){
        if (taskId == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        TaskEntity taskById = taskManageService.getTaskById(taskId);
        if (taskById == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        if (taskById.getQcType().equals(BusinessConstants.TaskConstants.AI_QC_TYPE)){
            if (!taskById.getAiQcStatus().equals(BusinessConstants.TaskConstants.AI_TASK_STATUS_STOP)){
                log.error("任务未暂停");
                return MessageBeanT.fail("任务未暂停");
            }
        }else if (taskById.getQcType().equals(BusinessConstants.TaskConstants.MANUAL_QC_TYPE)){
            if (!taskById.getQcObject().equals(BusinessConstants.TaskConstants.UPLOAD_QC_Object)){
                log.error("人工质检只支持对手动上传录音对象进行暂停");
                return MessageBeanT.fail("人工质检只支持对手动上传录音对象进行暂停");
            }else if (taskById.getQcObject().equals(BusinessConstants.TaskConstants.UPLOAD_QC_Object)&& !taskById.getCrmQcStatus().equals(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_STOP)){
                log.error("任务未暂停");
                return MessageBeanT.fail("任务未暂停");
            }
        }
        log.info("开始启动id为{}的任务", taskId);
        Boolean result =taskManageService.startTask(taskId);
        log.info("用户：{} 对id为{}的任务启动{}",user.getUser(), taskId, result?"成功":"失败");
        return result ? MessageBeanT.success() : MessageBeanT.fail("启动任务失败");
    }
    /**
     *根据id查询任务信息
     */
    @GetMapping("/getTask")
    public MessageBeanT getTask(@RequestParam("id") Integer id){
        if(id == null){
            log.error("任务id不能为空");
            return MessageBeanT.fail("任务id不能为空");
        }
        TaskEntity task = taskManageService.getTaskById(id);
        if(task == null){
            log.error("任务不存在");
            return MessageBeanT.fail("任务不存在");
        }
        //统计人工审核进度和ai质检进度
        TaskStatisticVO taskStatisticVO = taskManageService.getStatistic(task);
        BeanUtil.copyProperties(task, taskStatisticVO);
        return MessageBeanT.success(taskStatisticVO);
    }
    /**
     * 新建质检任务
     */
    @PostMapping("/addDialTask")
    public MessageBeanT addDialTask(@RequestBody SmartQCTaskRequest smartQCTaskRequest,
                                    @CurrentUser PreUacUser user){
        //获取需要的数据
        TaskDTO taskDTO = smartQCTaskRequest.getTaskDTO();
        taskDTO.setCreatedBy(user.getUser());
        List<ConditionGroup> conditionGroups = smartQCTaskRequest.getConditionGroups();
        Integer qcObject = taskDTO.getQcObject();

        //对参数进行判空
        if (smartQCTaskRequest== null&& taskDTO == null
                && conditionGroups== null&& conditionGroups.size() == 0){
            log.error("参数不能为空");
            return MessageBeanT.fail("参数不能为空");
        }
        if (taskManageService.getTasksByName(taskDTO.getTaskName())!=null){
            log.error("质检任务已存在");
            return MessageBeanT.fail("质检任务名称已存在");
        }
        //判断选取的模型是否存在
        if (!modelManageService.getModelById(smartQCTaskRequest.getTaskDTO().getModelId())){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        log.info("开始新建质检任务(外呼){}" , taskDTO.getTaskName());
        //根据质检类型获取对应的SQL语句，并查询对应的数据量（判断数据量是否达到最大值）
        String whereSql = fieldMetadataManageService.generateWhereSql(conditionGroups, qcObject);
        Integer count=0;
        if (qcObject.equals(BusinessConstants.TaskConstants.AI_QC_Object)){
            count=fieldMetadataFeignClient.queryAiDialCount(whereSql).getCount();
        }else if (qcObject.equals(BusinessConstants.TaskConstants.MANUAL_QC_Object)){
            count=fieldMetadataFeignClient.queryCrmDialCount(whereSql).getCount();
        }
        if (count==null||count>BusinessConstants.TaskDetailConstants.TASK_DETAIL_Max_DATA_COUNT||count==0){
            return MessageBeanT.fail("数据量超出最大值或没有符合条件的数据");
        }
        Boolean result = taskManageService.addDialTask(taskDTO, conditionGroups, whereSql,count);
        if ( !result){
            log.error("新建质检任务{}失败",taskDTO.getTaskName());
            return MessageBeanT.fail("新建质检任务失败");
        }
        log.info("新建质检任务{}成功",taskDTO.getTaskName());
        return MessageBeanT.success();
    }
    /**
     * 新建质检任务（手动上传录音）
     */
    @PostMapping("/addUploadTask")
    public MessageBeanT addUploadTask(@RequestBody SmartQCTaskRequest smartQCTaskRequest,
                                      @CurrentUser PreUacUser user){
        TaskDTO taskDTO = smartQCTaskRequest.getTaskDTO();
        List<String> filePathList = smartQCTaskRequest.getFilePathList();
        if (smartQCTaskRequest== null|| smartQCTaskRequest.getTaskDTO() == null|| filePathList == null||filePathList.size()==0){
            log.error("参数不能为空");
            return MessageBeanT.fail("参数不能为空");
        }
        if (taskManageService.getTasksByName(taskDTO.getTaskName())!=null){
            log.error("质检任务已存在");
            return MessageBeanT.fail("质检任务名称已存在");
        }
        //判断选取的模型是否存在
        if (!modelManageService.getModelById(smartQCTaskRequest.getTaskDTO().getModelId())){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        taskDTO.setCreatedBy(user.getUser());
        log.info("开始新建质检任务(手动上传录音){}" , taskDTO.getTaskName());
        Boolean result=taskManageService.addUploadTask(taskDTO,filePathList);
        log.info("用户：{} 新建质检任务{} {}", user.getUser(), taskDTO.getTaskName(), result?"成功":"失败");
        return result? MessageBeanT.success() : MessageBeanT.fail("新建质检任务失败(手动上传录音)");
    }
    /**
     *分页查询质检任务
     */
    @PostMapping("/getTasks")
    public MessageBeanT getTasks(@RequestBody TaskDTO taskDTO,
                                 @CurrentUser PreUacUser user){
        if(taskDTO.getQcType() == null){
            log.error("质检类型不能为空");
            return MessageBeanT.fail("质检类型不能为空");
        }
        Integer userPermission = userInfoService.getUserPermission(user);
        Page<TaskQueryVO> pageVO = taskManageService.getTasks(taskDTO,userPermission);
        return new MessageBeanT(CodeEnum.SUCCESS.code,"查询成功",  pageVO.getRecords(), pageVO.getTotal());
    }
}
