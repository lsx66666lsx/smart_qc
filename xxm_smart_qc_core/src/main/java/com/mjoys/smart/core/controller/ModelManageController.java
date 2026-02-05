package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.config.auth.CurrentUser;
import com.mjoys.smart.core.dto.ModelDTO;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.ModelManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.vo.ModelIdAndNameVO;
import com.mjoys.smart.core.vo.ModelVO;
import com.mjoys.uac.common.pojo.PreUacUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(("/modelManage"))
@Slf4j
@Validated
public class ModelManageController {
    @Autowired
    private ModelManageService modelManageService;

    @Autowired
    private TaskManageService taskManageService;
    /**
     * 添加模型
     * @param modelDTO
     * @return
     */
    @PostMapping("/addModel")
    public MessageBeanT addModel(@Validated @RequestBody ModelDTO modelDTO,
                                 @CurrentUser PreUacUser user){
        if(modelDTO.getModelType().equals(BusinessConstants.ModelConstants.MODEL_TYPE_AI) && StringUtils.isBlank(modelDTO.getApiKey())){
            log.error("模型类型为AI质检模型时，apiKey不能为空");
            return MessageBeanT.fail("请填写apiKey");
        }
        if(modelDTO.getModelType().equals(BusinessConstants.ModelConstants.MODEL_TYPE_MANUAL) && StringUtils.isNotBlank(modelDTO.getApiKey())){
            log.error("模型类型为人工质检模型时，apiKey不能填写");
            return MessageBeanT.fail("模型类型为人工质检模型时，apiKey不能填写");
        }
        //校验模型名称是否已经存在
        boolean modelNameExist = modelManageService.isModelNameExists(modelDTO);
        if(modelNameExist){
            log.error("模型名称已存在");
            return MessageBeanT.fail("模型名称已存在");
        }
        modelDTO.setCreatedBy(user.getUser());
        modelDTO.setUpdateBy(user.getUser());
        log.info("开始添加模型 名称：{}", modelDTO.getModelName());
        boolean result = modelManageService.addModel(modelDTO);
        log.info("用户：{} 添加模型：{}{}", user.getUser(), modelDTO.getModelName(),result?"成功":"失败");
        return result? MessageBeanT.success() :MessageBeanT.fail("添加模型失败");
    }
    /**
     * 删除模型
     * @param id
     * @return
     */
    @GetMapping("/deleteModel")
    public MessageBeanT deleteModel(@RequestParam("id") Integer id,
                                    @CurrentUser PreUacUser user){
        if(id == null){
            log.error("模型id不能为空");
            return MessageBeanT.fail("模型id不能为空");
        }
        if (id==1||id==2||id==3){
            log.error("系统内置模型，不允许删除");
            return MessageBeanT.fail("系统内置模型，不允许删除");
        }
        if(!modelManageService.getModelById(id)){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        List<TaskEntity> taskInfo = taskManageService.getTaskInfo(new TaskDTO().setModelId(id));
        if (taskInfo.size() > 0){
            for (TaskEntity taskEntity : taskInfo){
                if(!taskEntity.getCrmQcStatus().equals(BusinessConstants.TaskConstants.MANUAL_TASK_STATUS_FINISH)){
                    log.error("模型正在被使用，请先停止该模型下的质检任务");
                    return MessageBeanT.fail("模型正在被使用，请先停止该模型下的质检任务");
                }
            }
        }
        log.info("开始删除id为{}的模型", id);
        boolean result = modelManageService.deleteModelById(id,user);
        log.info("用户：{} 删除id为{}的模型", user.getUser(), id);
        return result? MessageBeanT.success() :MessageBeanT.fail("删除模型失败");
    }
    /**
     * 更新模型
     * @param modelDTO
     * @return
     */
    @PostMapping("/updateModel")
    public MessageBeanT updateModel(@Validated @RequestBody ModelDTO modelDTO,
                                    @CurrentUser PreUacUser user){
        log.info("开始更新id为{}的模型", modelDTO.getId());
        if(modelDTO.getId() == null){
            log.error("模型id不能为空");
            return MessageBeanT.fail("模型id不能为空");
        }
        //校验模型是否存在
        if(!modelManageService.getModelById(modelDTO.getId())){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        //校验修改后模型名称是否已经存在（排除自身）
        boolean modelNameExist = modelManageService.isModelNameExists(modelDTO);
        if(modelNameExist){
            log.error("模型名称已存在");
            return MessageBeanT.fail("模型名称已存在");
        }
        if(modelDTO.getModelType().equals(BusinessConstants.ModelConstants.MODEL_TYPE_AI) && StringUtils.isBlank(modelDTO.getApiKey())){
            log.error("模型类型为AI质检模型时，apiKey不能为空");
            return MessageBeanT.fail("请填写apiKey");
        }
        if(modelDTO.getModelType().equals(BusinessConstants.ModelConstants.MODEL_TYPE_MANUAL) && StringUtils.isNotBlank(modelDTO.getApiKey())){
            log.error("模型类型为人工质检模型时，apiKey不能填写");
            return MessageBeanT.fail("模型类型为人工质检模型时，apiKey不能填写");
        }
        //TODO 获取当前登录用户
        log.info("开始更新模型：{}",  modelDTO.getModelName());
        boolean result = modelManageService.updateModel(modelDTO,user);
        log.info("用户：{} 更新模型：{}{}", user.getUser(), modelDTO.getModelName(),result?"成功":"失败");
        return result ? MessageBeanT.success() : MessageBeanT.fail("更新模型失败");
    }
    /**
     * 获取模型列表
     * @return
     */
    @GetMapping("/getModels")
    public MessageBeanT getModel(){
        List<ModelVO> modelVOList = modelManageService.getModels();
        if(modelVOList.isEmpty()){
            log.error("模型列表为空");
            return MessageBeanT.noData();
        }
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(),"获取模型列表成功",modelVOList,Long.valueOf(modelVOList.size()));
    }
    /**
     * 获取模型id和名称列表
     * @return
     */
    @GetMapping("/getModelIdAndName")
    public MessageBeanT getModelIdAndName(@RequestParam(value = "modelType") Integer modelType){
        if(modelType == null){
            log.error("模型类型不能为空");
            return MessageBeanT.fail("模型类型不能为空");
        }
        List<ModelIdAndNameVO> list = modelManageService.getModelIdAndName(modelType);
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(),"获取模型id和名称列表成功",list,Long.valueOf(list.size()));
    }
}
