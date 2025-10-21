package com.mjoys.smart.feign;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.entity.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Component
@FeignClient(name = "XXM-MANAGE")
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
     * 查询某个坐席，未在mange主分支实现
     */
    @GetMapping("/v1/qcSmart/querySeatById")
    UacUserSmartVo querySeatById(@RequestParam("id") Integer id,
                                 @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的AI转人工数据量
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryAiDialCount")
    DialCountVo queryAiDialCount(@RequestBody String result,
                                 @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的人工外呼数据量
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryCrmDialCount")
    DialCountVo queryCrmDialCount(@RequestBody String result,
                                  @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的AI转人工数据
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryAiDialResult")
    List<DialResultVo> queryAiDialResult(@RequestBody String result,
                                         @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    /**
     * 查询某任务筛选的人工外呼数据
     * @param result
     * @param form
     * @return
     */
    @PostMapping("/v1/qcSmart/queryCrmDialResult")
    List<DialResultVo> queryCrmDialResult(@RequestBody String result,
                                   @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);


    //未在mange主分支实现
    @PostMapping("/v1/qcSmart/queryNewAiDialResult")
    DialResultVo queryNewAiDialResult(@RequestBody String result,
                                             @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);
    /**
     * 获取某任务筛选的AI转人工数据内容
     * @param dialId
     * @param form
     * @return
     */
    @GetMapping("/v1/qcSmart/queryAiDialContent")
    DialContentVo queryAiDialContent(@RequestParam("dialId") Integer dialId,
                                     @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);
    /**
     * 批量获取某任务筛选的AI转人工数据内容
     * @param
     * @param form
     * @return
     */
    @GetMapping("/v1/qcSmart/queryBatchAiDialContent")
    List<DialContentVo> queryBatchAiDialContent(@RequestParam("dialIdList") List<Integer> dialIdList,
                                          @RequestParam("page") Integer page,
                                          @RequestParam("pageSize") Integer pageSize,
                                          @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    @GetMapping("/v1/qcSmart/queryAiDialRecordFilePath")
    DialFilePathVo queryAiDialRecordFilePath(@RequestParam("dialId") Integer dialId,
                                             @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);
    //未在mange主分支实现
    @GetMapping("/v1/qcSmart/queryCrmDialRecordFilePath")
    DialFilePathVo queryCrmDialRecordFilePath(@RequestParam("crmDialId") Integer crmDialId,
                                              @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    @PostMapping("/v1/sys_notify/save")
    ManageResponseVO<Void> submitAnnouncement(@RequestBody AnnouncementSubmit announcementSubmit,
                                              @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);
}
