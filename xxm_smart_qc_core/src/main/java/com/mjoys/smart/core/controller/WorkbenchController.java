package com.mjoys.smart.core.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.enums.CodeEnum;
import com.mjoys.smart.core.dto.WorkbenchQueryDTO;
import com.mjoys.smart.core.service.biz.WorkbenchManageService;
import com.mjoys.smart.core.vo.WorkbenchVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
//    @TokenVerification
    @PostMapping("/workbench")
    public MessageBeanT workbench(@RequestBody WorkbenchQueryDTO workbenchQueryDTO, @RequestParam("userId") Integer userId){ //TODO 获取当前用户信息
/*        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String authorization = request.getHeader("Authorization");
        MjoysUser user = tokenManager.getMjoysUserByToken(authorization);*/
        if(workbenchQueryDTO.getTaskType() == null){
            log.error("任务类型不能为空");
            return MessageBeanT.fail("任务类型不能为空");
        }
        Page<WorkbenchVO> page = workbenchManageService.queryWorkbench(workbenchQueryDTO, userId);
        return new MessageBeanT(CodeEnum.SUCCESS.getCode(), CodeEnum.SUCCESS.getDesc(), page.getRecords(), page.getTotal());
    }
}
