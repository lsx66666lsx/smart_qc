package com.mjoys.smart.core.controller;


import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.config.auth.CurrentUser;
import com.mjoys.smart.core.dto.RuleDTO;
import com.mjoys.smart.core.service.biz.ModelManageService;
import com.mjoys.smart.core.service.biz.RuleManageService;
import com.mjoys.smart.core.vo.RuleVO;
import com.mjoys.uac.common.pojo.PreUacUser;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping ("/ruleManage")
@Slf4j
public class RuleManageController {
    @Autowired
    private RuleManageService ruleManageService;
    @Autowired
    private ModelManageService modelManageService;
    /**
     * 添加质检规则
     * @param ruleDTO
     */
    @PostMapping("/addRule")
    public MessageBeanT addRule(@Valid @RequestBody RuleDTO ruleDTO,
                                @CurrentUser PreUacUser user){
        //校验规则编号是否唯一
        boolean isCodeExist = ruleManageService.isRuleCodeExist(ruleDTO);
        if(isCodeExist){
            log.error("规则编号已存在");
            return MessageBeanT.fail("规则编号已存在");
        }
        //校验规则名称是否唯一
        Boolean isNameExist = ruleManageService.isRuleNameExist(ruleDTO);
        if(isNameExist){
            log.error("规则名称已存在");
            return MessageBeanT.fail("规则名称已存在");
        }
        if(!modelManageService.getModelById(ruleDTO.getModelId())){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        // TODO 获取当前登录用户
        log.info("用户：{}添加质检规则:{}", "admin", ruleDTO.getRuleName());
        boolean result = ruleManageService.addRule(ruleDTO);
        log.info("用户：{}添加质检规则{}", "admin", result?"成功":"失败");
        return  result? MessageBeanT.success() : MessageBeanT.fail("添加规则失败");
    }
    /**
     * 删除质检规则
     * @param id
     */
    @GetMapping("/deleteRule")
    public MessageBeanT deleteRule(@RequestParam("id") Integer id,
                                   @CurrentUser PreUacUser user){
        if(id == null){
            log.error("规则id不能为空");
            return MessageBeanT.fail("规则id不能为空");
        }

        if(!ruleManageService.isRuleExist(id)){
            log.error("规则不存在");
            return MessageBeanT.fail("规则不存在");
        }
        // TODO 获取当前登录用户
        log.info("用户：{}删除id为{}的质检规则", "admin", id);
        boolean result = ruleManageService.deleteRuleById(id);
        log.info("用户：{}删除id为{}的质检规则{}", "admin", id,result?"成功":"失败");
        return result? MessageBeanT.success() : MessageBeanT.fail("删除规则失败");
    }
    /**
     * 编辑质检规则
     * @param ruleDTO
     */
    @PostMapping("/updateRule")
    public MessageBeanT updateRule(@Valid @RequestBody RuleDTO ruleDTO,
                                   @CurrentUser PreUacUser user){
        if(ruleDTO.getId() == null){
            log.error("规则id不能为空");
            return MessageBeanT.fail("规则id不能为空");
        }
        if(ruleDTO.getModelId() == null){
            log.error("模型id不能为空");
            return MessageBeanT.fail("模型id不能为空");
        }
        if(!ruleManageService.isRuleExist(ruleDTO.getId())){
            log.error("规则不存在");
            return MessageBeanT.fail("规则不存在");
        }
        if(!modelManageService.getModelById(ruleDTO.getModelId())){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        if(ruleManageService.isRuleNameExist(ruleDTO)){
            log.error("规则名称已存在");
            return MessageBeanT.fail("规则名称已存在");
        }
        if (ruleManageService.isRuleCodeExist(ruleDTO)){
            log.error("规则编号已存在");
            return MessageBeanT.fail("规则编号已存在");
        }
        // TODO 获取当前登录用户
        log.info("用户：{}编辑id为{}的质检规则", "admin", ruleDTO.getId());
        boolean result = ruleManageService.updateRule(ruleDTO);
        log.info("用户：{}编辑id为{}的质检规则{}", "admin", ruleDTO.getId(), result?"成功":"失败");
        return result ? MessageBeanT.success() : MessageBeanT.fail("更新质检规则失败");
    }
    /**
     * 查询某模型下的质检规则
     * @param modelId
     */
    @GetMapping("/getRules")
    public MessageBeanT getRules(@RequestParam("modelId") Integer modelId){
        if(modelId == null){
            log.error("模型id不能为空");
            return MessageBeanT.fail("模型id不能为空");
        }
        if(!modelManageService.getModelById(modelId)){
            log.error("模型不存在");
            return MessageBeanT.fail("模型不存在");
        }
        List<RuleVO> ruleVOList = ruleManageService.getRulesByModelId(modelId);
        if(ruleVOList.isEmpty()){
            log.error("该模型下没有质检规则");
            return MessageBeanT.noData();
        }
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(), "查询规则列表成功", ruleVOList, Long.valueOf(ruleVOList.size()));
    }
}
