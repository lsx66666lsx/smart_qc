package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.config.auth.CurrentUser;
import com.mjoys.smart.core.dto.request.SmartQCTaskRequest;
import com.mjoys.smart.core.service.biz.FieldMetadataManageService;
import com.mjoys.smart.core.service.biz.UserInfoService;
import com.mjoys.smart.entity.ConditionGroup;
import com.mjoys.smart.entity.DialCountVo;
import com.mjoys.smart.entity.UacUserSmartVo;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.uac.common.pojo.PreUacUser;
import jakarta.annotation.Resource;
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

    @Resource
    private UserInfoService userInfoService;
    /**
     * 获取所有用户
     * @return
     */
    @GetMapping("/getUserList")
    public MessageBeanT getUserList(@CurrentUser PreUacUser user) {
        List<UacUserSmartVo> uacUserVos = fieldMetadataFeignClient.queryAllUsers();
        Integer userPermission = userInfoService.getUserPermission(user);
        if (userPermission != null) {
            uacUserVos.removeIf(uacUser -> !uacUser.getUserId().equals(userPermission));
        }
        return MessageBeanT.success(uacUserVos);
    }

    /**
     * 查询所有的坐席
     * @return
     */
    @GetMapping("/queryAllSeat")
    public MessageBeanT queryAllSeat(){
        List<UacUserSmartVo> uacUsers = fieldMetadataFeignClient.queryAllSeat();
        return MessageBeanT.success(uacUsers);
    }

    @PostMapping("/getDialResultCount")
    public MessageBeanT getDialResultCount(@RequestBody SmartQCTaskRequest request){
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
        if(qcObject.equals(BusinessConstants.TaskConstants.AI_QC_Object)){
            log.info("开始远程调用manage接口查询AI转人工的数据总量");
            dialResultCountVo = fieldMetadataFeignClient.queryAiDialCount(result);
            log.info("远程调用manage接口查询AI转人工的数据总量为{}",dialResultCountVo.getCount());
        }else if(qcObject.equals(BusinessConstants.TaskConstants.MANUAL_QC_Object)) {
            log.info("开始远程调用manage接口查询人工外呼的数据总量");
            dialResultCountVo = fieldMetadataFeignClient.queryCrmDialCount(result);
            log.info("远程调用manage接口查询人工外呼的数据总量为{}",dialResultCountVo.getCount());
        }
        return MessageBeanT.success(dialResultCountVo);
    }
}
