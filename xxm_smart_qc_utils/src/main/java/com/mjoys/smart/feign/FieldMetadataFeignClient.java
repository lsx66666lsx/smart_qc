package com.mjoys.smart.feign;

import com.mjoys.smart.entity.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Component
@FeignClient(value = "XXM-MANAGE")
public interface FieldMetadataFeignClient {
    /**
     * 查询所有用户
     * @return
     */
    @GetMapping("/manage/v1/qcSmart/queryAllUsers")
    List<UacUserSmartVo> queryAllUsers();

    /**
     * 查询所有的坐席
     * @return
     */
    @GetMapping("/manage/v1/qcSmart/queryAllSeat")
    List<UacUserSmartVo> queryAllSeat() ;

    //查询某任务筛选的AI转人工数据量
    @PostMapping("/manage/v1/qcSmart/queryAiDialCount")
    DialCountVo queryAiDialCount(@RequestBody String result);

    //查询某任务筛选的人工外呼数据量
    @PostMapping("/manage/v1/qcSmart/queryCrmDialCount")
    DialCountVo queryCrmDialCount(@RequestBody String result);

    //查询某任务筛选的AI转人工数据
    @PostMapping("/manage/v1/qcSmart/queryAiDialResult")
    List<DialResultVo> queryAiDialResult(@RequestBody String result);

    //查询某任务筛选的人工外呼数据
    @PostMapping("/manage/v1/qcSmart/queryCrmDialResult")
    List<DialResultVo> queryCrmDialResult(@RequestBody String result);


    //获取某任务筛选的AI转人工数据内容（AI外呼、转人工、主动介入）
    @GetMapping("/manage/v1/qcSmart/queryAiDialContent")
    DialContentVo queryAiDialContent(@RequestParam("dialId") Integer dialId);

    //获取某任务筛选的人工外呼数据内容
    @GetMapping("/manage/v1/qcSmart/queryCrmDialContent")
    DialContentVo queryCrmDialContent(@RequestParam("id") Integer id);

    //批量获取某任务筛选的AI转人工数据内容（AI外呼、转人工、主动介入）
    @GetMapping("/manage/v1/qcSmart/queryBatchAiDialContent")
    List<DialContentVo> queryBatchAiDialContent(@RequestParam("dialIdList") List<Integer> dialIdList,
                                          @RequestParam("page") Integer page,
                                          @RequestParam("pageSize") Integer pageSize);
    //批量获取某任务筛选的人工外呼数据内容
    @GetMapping("/manage/v1/qcSmart/queryBatchManualDialContent")
    List<DialContentVo> queryBatchManualDialContent(@RequestParam("idList") List<Integer> idList,
                                                    @RequestParam("page") Integer page,
                                                    @RequestParam("pageSize") Integer pageSize);


    @GetMapping("/manage/v1/qcSmart/queryAiDialRecordFilePath")
    DialFilePathVo queryAiDialRecordFilePath(@RequestParam("dialId") Integer dialId);


    //查询新数据的坐席信息（来源：数据追加）未在mange主分支实现
    @PostMapping("/manage/v1/qcSmart/queryNewAiDialResult")
    DialResultVo queryNewAiDialResult(@RequestBody String result);

    //查询新数据的坐席信息（来源：数据追加）未在mange主分支实现
    @PostMapping("/manage/v1/qcSmart/queryNewCrmDialResult")
    DialResultVo queryNewCrmDialResult(@RequestBody String result);

    //查询人工外呼录音文件的地址-未在mange主分支实现
    @GetMapping("/manage/v1/qcSmart/queryCrmDialRecordFilePath")
    DialFilePathVo queryCrmDialRecordFilePath(@RequestParam("crmDialId") Integer crmDialId);

    //查询某个坐席，未在mange主分支实现
    @GetMapping("/manage/v1/qcSmart/querySeatById")
    UacUserSmartVo querySeatById(@RequestParam("id") Integer id);

    //向消息中心发送消息
    @PostMapping("/manage/v1/sys_notify/save")
    ManageResponseVO<Void> submitAnnouncement(@RequestBody AnnouncementSubmit announcementSubmit);

    //根据机构编号查询机构信息
    @GetMapping("/manage/v1/qcSmart/queryBankOrgByCode")
    BankOrgVo queryBankOrgByCode(@RequestParam("accountId") Integer accountId,
                                 @RequestParam("code") String code);

    //查询所有的场景信息
    @GetMapping("/manage/v1/qcSmart/queryAllBusiness")
    List<BusinessVo> queryAllBusiness();

    //根据场景id查询场景名称
    @GetMapping("/manage/v1/qcSmart/queryBusinessById")
    BusinessVo queryBusinessById(@RequestParam("id") Integer id);
}
