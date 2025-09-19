package com.mjoys.smart.core.controller;

import com.mjoys.TokenManager;
import com.mjoys.annotations.TokenVerification;
import com.mjoys.dto.MjoysUser;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.core.dto.WorkbenchQueryDTO;
import com.mjoys.smart.core.service.biz.WorkbenchManageService;
import com.mjoys.smart.core.vo.WorkbenchVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@RestController
@RequestMapping("/workbenchManage")
@Slf4j
public class WorkbenchController {
    @Autowired
    private WorkbenchManageService workbenchManageService;

//    @Autowired
//    private TokenManager tokenManager;
    /**
     * 获取工作台信息
     * @param workbenchQueryDTO
     * @return
     */
    @TokenVerification
    @PostMapping("/workbench")
    public MessageBeanT workbench(@RequestBody WorkbenchQueryDTO workbenchQueryDTO, @RequestParam("userId") Integer userId){ //TODO 获取当前用户信息
/*        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String authorization = request.getHeader("Authorization");
        MjoysUser user = tokenManager.getMjoysUserByToken(authorization);*/
        log.info("开始获取工作台信息");
        if(workbenchQueryDTO.getTaskType() == null){
            log.error("任务类型不能为空");
            return MessageBeanT.fail("任务类型不能为空");
        }
        List<WorkbenchVO> workbenchVOList = workbenchManageService.queryWorkbench(workbenchQueryDTO, userId);
        return MessageBeanT.success(workbenchVOList);
    }
}
