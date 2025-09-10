package com.mjoys.smart.feign;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.feign.entity.DialResultCountVo;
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
     * 查询所有的坐席
     * @return
     */
    @GetMapping("/v1/qcSmart/queryAllSeat")
    List<UacUserSmartVo> queryAllSeat(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form) ;

    /**
     * 查询某任务筛选的AI转人工数据量
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryAiDialCount")
    DialResultCountVo queryAiDialCount(@RequestBody String result,
                                       @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的人工外呼数据量
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryCrmDialCount")
    DialResultCountVo queryCrmDialCount(@RequestBody String result,
                                              @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的AI转人工数据
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryAiDialResult")
    DialResultCountVo queryAiDialResult(@RequestBody String result,
                                             @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的人工外呼数据
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryCrmDialResult")
    DialResultCountVo queryCrmDialResult(@RequestBody String result,
                                              @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);
}
