package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.dto.request.SmartQCTaskRequest;
import com.mjoys.smart.core.service.biz.FieldMetadataManageService;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.entity.DialCountVo;
import com.mjoys.smart.entity.DialResultVo;
import com.mjoys.smart.entity.UacUserSmartVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feignManage")
@Slf4j
public class FeignController {
    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    @Resource
    private FieldMetadataManageService fieldMetadataManageService;

    /**
     * 获取所有用户
     * @return
     */
    @GetMapping("/getUserList")
    public MessageBeanT getUserList() {
        List<UacUserSmartVo> uacUserVos = fieldMetadataFeignClient.queryAllUsers(BusinessConstants.SecurityConstants.FROM_IN);
        return MessageBeanT.success(uacUserVos);
    }

    /**
     * 查询所有的坐席
     * @return
     */
    @GetMapping("/queryAllSeat")
    public MessageBeanT queryAllSeat(){
        List<UacUserSmartVo> uacUsers = fieldMetadataFeignClient.queryAllSeat(BusinessConstants.SecurityConstants.FROM_IN);
        return MessageBeanT.success(uacUsers);
    }

    @GetMapping("/getDialResultCount")
    public MessageBeanT getDialResultCount(@RequestBody SmartQCTaskRequest request){
        String form = BusinessConstants.SecurityConstants.FROM_IN;
        List<ConditionGroup> conditionGroups = request.getConditionGroups();
        Integer qcObject = request.getTaskDTO().getQcObject();
        log.info("开始拼接条件SQL");
        String result = fieldMetadataManageService.generateWhereSql(conditionGroups, qcObject);
        if (result.trim().isEmpty()) {
            log.error("生成查询条件失败");
            throw new RuntimeException("生成查询条件失败");
        }
        log.info("条件SQL拼接完成,拼接结果为：{}",result);
        DialCountVo dialResultCountVo=null;
        if(qcObject==BusinessConstants.TaskConstants.AI_QC_Object){
            log.info("开始远程调用manage接口查询AI转人工的数据总量");
            dialResultCountVo = fieldMetadataFeignClient.queryAiDialCount(result, form);
            //测试用例（没有问题）
//            List<DialResultVo> dialResultVos = fieldMetadataFeignClient.queryAiDialResult(conditionSql, form);
//            DialContentVo dialContentVo = fieldMetadataFeignClient.queryAiDialContent(dialResultVos.get(0).getId(), form);
            log.info("远程调用manage接口查询AI转人工的数据总量为{}",dialResultCountVo.getCount());
        }else if(qcObject==BusinessConstants.TaskConstants.MANUAL_QC_Object) {
            log.info("开始远程调用manage接口查询人工外呼的数据总量");
            dialResultCountVo = fieldMetadataFeignClient.queryCrmDialCount(result, form);
            List<DialResultVo> dialResultVos = fieldMetadataFeignClient.queryCrmDialResult(result, form);
            log.info("远程调用manage接口查询人工外呼的数据总量为{}",dialResultCountVo.getCount());
        }
        return MessageBeanT.success(dialResultCountVo);
    }
}
