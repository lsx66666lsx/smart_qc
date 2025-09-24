package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.ConditionEnum;
import com.mjoys.smart.core.service.biz.FieldMetadataManageService;
import com.mjoys.smart.core.vo.AiDialCallTypeResponse;
import com.mjoys.smart.core.vo.FieldMetadataVO;
import com.mjoys.smart.core.vo.OperatorsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/fieldMetadata/Manage")
@Slf4j
public class FieldMetadataController {
    @Autowired
    private FieldMetadataManageService manageService;

    /**
     * 查询所有条件字段信息
     */
    @GetMapping("/getFieldMetadata")
    public MessageBeanT getFieldMetadata(@RequestParam("qcObject") Integer qcObject ){
        if(qcObject == null){
            log.error("质检对象不能为空");
            return MessageBeanT.fail("质检对象不能为空");
        }
        List<FieldMetadataVO> list = manageService.getFileMetadata(qcObject);
        if(list == null || list.isEmpty()){
            return MessageBeanT.noData();
        }
        return MessageBeanT.success(list);
    }
    /**
     *获取所有操作符
     */
    @GetMapping("/getOperatorList")
    public MessageBeanT getOperatorList(){
        List<OperatorsResponse> list = manageService.getOperatorList();
        if(list == null || list.isEmpty()){
            return MessageBeanT.noData();
        }
        return MessageBeanT.success(list);
    }

    /**
     * 获取AI外呼通话类型
     */
    @GetMapping("/getAiDialType")
    public MessageBeanT getAiDialType(){
        List<AiDialCallTypeResponse> list = manageService.getAiDialType();
        return MessageBeanT.success(list);
    }
}
