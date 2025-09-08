package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import com.mjoys.smart.feign.entity.BankOrg;
import com.mjoys.smart.feign.entity.CompanyBusinessSmartVo;
import com.mjoys.smart.feign.entity.DataSourceBatch;
import com.mjoys.smart.feign.entity.UacUserSmartVo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/feignManage")
@Slf4j
public class FeignController {
    @Resource
    private FieldMetadataFeignClient fieldMetadataFeignClient;

    /**
     * 获取所有用户
     * @param request
     * @return
     */
    @GetMapping("/getUserList")
    public MessageBeanT getUserList(HttpServletRequest request) {
        List<UacUserSmartVo> uacUserVos = fieldMetadataFeignClient.queryAllUsers(request.getHeader(BusinessConstants.SecurityConstants.FROM));
        return MessageBeanT.success(uacUserVos);
    }
    /**
     * 查询所有场景
     * @return
     */
    @GetMapping("/getBusinessList")
    public MessageBeanT queryAllBusiness(HttpServletRequest request){
        List<CompanyBusinessSmartVo> companyBusinessList = fieldMetadataFeignClient.queryAllBusiness(request.getHeader(BusinessConstants.SecurityConstants.FROM));
        return MessageBeanT.success(companyBusinessList);
    }



    /**
     * 获取所有批次
     * @return
     */
    @GetMapping("/queryAllBatch")
    public MessageBeanT queryAllBatch(@RequestHeader("from") String form){
        List<DataSourceBatch> dataSourceBatches = fieldMetadataFeignClient.queryAllBatch(form);
        return MessageBeanT.success(dataSourceBatches);
    }

    /**
     * 查询所有的机构
     * @return
     */
    @GetMapping("/queryAllOrg")
    public MessageBeanT queryAllOrg(@RequestHeader("from") String form){
        List<BankOrg> bankOrgs = fieldMetadataFeignClient.queryAllOrg(form);
        return MessageBeanT.success(bankOrgs);
    }

//    /**
//     * 查询所有的坐席
//     * @return
//     */
//    @GetMapping("/queryAllSeat")
//    public MessageBeanT queryAllSeat(@RequestHeader("from") String form){
//        List<UacUser> uacUsers = fieldMetadataFeignClient.queryAllSeat(form);
//        return MessageBeanT.success(uacUsers);
//    }
}
