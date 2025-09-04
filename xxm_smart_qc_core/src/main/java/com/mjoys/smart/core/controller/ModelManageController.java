package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.ModelDTO;
import com.mjoys.smart.core.service.biz.ModelManageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(("/modelManage"))
@Slf4j
@Validated
public class ModelManageController {
    @Autowired
    private ModelManageService modelManageService;
    @PostMapping("/addModel")
    public MessageBeanT addModel(@Validated @RequestBody ModelDTO modelDTO){
        log.info("开始添加模型", modelDTO);
        if(modelDTO.getModelType() == 1 && StringUtils.isBlank(modelDTO.getApiKey())){
            log.error("模型类型为1时，apiKey不能为空");
            return MessageBeanT.fail("请填写apiKey");
        }
        //校验模型名称是否已经存在
        boolean modelNameExist = modelManageService.getModelByName(modelDTO.getModelName());
        if(modelNameExist){
            log.error("模型名称已存在");
            return MessageBeanT.fail("模型名称已存在");
        }
        Boolean result = modelManageService.addModel(modelDTO);
        return result? MessageBeanT.success(CodeEnum.SUCCESS) :MessageBeanT.fail("添加模型失败");
    }
}
