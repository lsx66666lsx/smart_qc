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

    //查询某任务筛选的AI转人工数据量
    @PostMapping("/v1/qcSmart/queryAiDialCount")
    DialCountVo queryAiDialCount(@RequestBody String result,
                                 @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //查询某任务筛选的人工外呼数据量
    @PostMapping("/v1/qcSmart/queryCrmDialCount")
    DialCountVo queryCrmDialCount(@RequestBody String result,
                                  @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //查询某任务筛选的AI转人工数据
    @PostMapping("/v1/qcSmart/queryAiDialResult")
    List<DialResultVo> queryAiDialResult(@RequestBody String result,
                                         @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //查询某任务筛选的人工外呼数据
    @PostMapping("/v1/qcSmart/queryCrmDialResult")
    List<DialResultVo> queryCrmDialResult(@RequestBody String result,
                                   @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);


    //获取某任务筛选的AI转人工数据内容
    @GetMapping("/v1/qcSmart/queryAiDialContent")
    DialContentVo queryAiDialContent(@RequestParam("dialId") Integer dialId,
                                     @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //批量获取某任务筛选的AI转人工数据内容
    @GetMapping("/v1/qcSmart/queryBatchAiDialContent")
    List<DialContentVo> queryBatchAiDialContent(@RequestParam("dialIdList") List<Integer> dialIdList,
                                          @RequestParam("page") Integer page,
                                          @RequestParam("pageSize") Integer pageSize,
                                          @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    @GetMapping("/v1/qcSmart/queryAiDialRecordFilePath")
    DialFilePathVo queryAiDialRecordFilePath(@RequestParam("dialId") Integer dialId,
                                             @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);


    //查询新数据的坐席信息（来源：数据追加）未在mange主分支实现
    @PostMapping("/v1/qcSmart/queryNewAiDialResult")
    DialResultVo queryNewAiDialResult(@RequestBody String result,
                                      @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //查询人工外呼录音文件的地址-未在mange主分支实现
    @GetMapping("/v1/qcSmart/queryCrmDialRecordFilePath")
    DialFilePathVo queryCrmDialRecordFilePath(@RequestParam("crmDialId") Integer crmDialId,
                                              @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //查询某个坐席，未在mange主分支实现
    @GetMapping("/v1/qcSmart/querySeatById")
    UacUserSmartVo querySeatById(@RequestParam("id") Integer id,
                                 @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //向消息中心发送消息
    @PostMapping("/v1/sys_notify/save")
    ManageResponseVO<Void> submitAnnouncement(@RequestBody AnnouncementSubmit announcementSubmit,
                                              @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //根据机构编号查询机构信息
    @GetMapping("/v1/sys_notify/queryBankOrgByCode")
    BankOrgVo queryBankOrgByCode(@RequestParam("code") String code,
                                 @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //查询所有的场景信息
    @GetMapping("/v1/sys_notify/queryAllBusiness")
    List<BusinessVo> queryAllBusiness(@RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);

    //根据场景id查询场景名称
    @GetMapping("/v1/sys_notify/queryBusinessById")
    BusinessVo queryBusinessById(@RequestParam("id") Integer id,
                                 @RequestHeader(BusinessConstants.SecurityConstants.FROM) String form);
}
