package com.mjoys.smart.feign;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.feign.entity.BankOrg;
import com.mjoys.smart.feign.entity.CompanyBusinessSmartVo;
import com.mjoys.smart.feign.entity.DataSourceBatch;
import com.mjoys.smart.feign.entity.UacUserSmartVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Component
@FeignClient(name = "XXM-MANAGE",url = "192.168.173.29:8061")
public interface FieldMetadataFeignClient {
    /**
     * 查询所有用户
     * @return
     */
    @GetMapping("/v1/qcSmart/queryAllUsers")
    List<UacUserSmartVo> queryAllUsers(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询所有场景
     * @return
     */
    @GetMapping("/v1/qcSmart/queryAllBusiness")
    List<CompanyBusinessSmartVo> queryAllBusiness(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 获取所有批次
     * @return
     */
    @GetMapping("/v1/qcSmart/queryAllBatch")
    List<DataSourceBatch> queryAllBatch(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询所有的机构
     * @return
     */
    @GetMapping("/v1/qcSmart/queryAllOrg")
    List<BankOrg> queryAllOrg(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form) ;

//    /**
//     * 查询所有的坐席
//     * @return
//     */
//    @GetMapping("/v1/qcSmart/queryAllSeat")
//    List<UacUser> queryAllSeat(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form) ;
}
