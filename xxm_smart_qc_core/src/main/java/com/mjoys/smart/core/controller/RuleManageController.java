package com.mjoys.smart.core.controller;


import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.RuleDTO;
import com.mjoys.smart.core.service.biz.RuleManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping ("/ruleManage")
@Slf4j
public class RuleManageController {
    @Autowired
    private RuleManageService ruleManageService;
    /**
     * 添加质检规则
     *
     */
    @PostMapping("/addRule")
    public MessageBeanT addRule(@RequestBody RuleDTO ruleDTO){
        log.info("添加质检规则" + ruleDTO);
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
        //保存规则
        Boolean result = ruleManageService.addRule(ruleDTO);
        return result ? MessageBeanT.success() : MessageBeanT.fail("添加规则失败");
    }

}
