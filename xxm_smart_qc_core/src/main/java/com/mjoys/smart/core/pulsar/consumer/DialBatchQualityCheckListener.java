package com.mjoys.smart.core.pulsar.consumer;

import com.alibaba.fastjson2.JSON;
import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.common.constants.PulsarTopicConstant;
import com.mjoys.smart.core.dto.TaskDTO;
import com.mjoys.smart.core.dto.request.DialBatchQualityCheckRequest;
import com.mjoys.smart.core.service.biz.TaskDetailManageService;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.entity.QualityCheckResponse;
import com.mjoys.smart.core.service.biz.AsyncDifyBatchService;
import com.mjoys.smart.utils.StringHandleUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.SubscriptionType;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
/**
 * 对任务详情进行批量AI质检（创建质检任务，开启质检任务，数据追加）
 */
@Slf4j
@Component
public class DialBatchQualityCheckListener{
    @Resource
    private AsyncDifyBatchService asyncDifyBatchService;

    @Resource
    private TaskDetailManageService taskDetailManageService;

    @Resource
    private TaskManageService taskManageService;
    @PulsarListener(
            topics = PulsarTopicConstant.DIAL_BATCH_QUALITY_CHECK_TOPIC,
            subscriptionName = "dial-batch-quality-subscription",
            subscriptionType = SubscriptionType.Exclusive,
            concurrency = "1",
            schemaType = SchemaType.STRING
    )
    public void onMessage(String message) {
        String unCompress = StringHandleUtils.uncompress(message);
        //质检任务中的所有任务详情
        log.info("DialBatchQualityCheckListener接收到质检数据 ");
        List<DialBatchQualityCheckRequest> dialBatchQualityCheckRequests = JSON.parseArray(unCompress, DialBatchQualityCheckRequest.class);
        CompletableFuture<List<QualityCheckResponse>> batchFutureChain = asyncDifyBatchService.
                batchQualityCheckWithPartition(dialBatchQualityCheckRequests, "user", BusinessConstants.TaskDetailConstants.TASK_DETAIL_MAX_RETRIES);

        // 添加结果处理链
        batchFutureChain
                .thenApply(list -> {
                    // 处理结果并返回
                    log.info("批量调用完成，共处理 {} 个任务", list.size());

                    // 统计成功和合格数量
                    long successCount = list.stream()
                            .filter(QualityCheckResponse::isSuccess).count();

                    System.out.printf("任务详情进行AI质检的成功率: %.1f%%%n", successCount * 100.0 / list.size());

                    return list;
                })
                .thenAccept(resultList -> {

                    if (dialBatchQualityCheckRequests.get(0).getAiQcTaskIdAndQCStatus()!=null&&
                            dialBatchQualityCheckRequests.get(0).getAiQcTaskIdAndQCStatus().size()>0){
                        //对追加的任务进行处理(数据追加)
                        taskManageService.updateBatchTask(dialBatchQualityCheckRequests.get(0).getAiQcTaskIdAndQCStatus(),
                                BusinessConstants.TaskConstants.AI_TASK_STATUS_FINISH,
                                LocalDateTime.now());
                    }else{
                        //判断某任务下的任务详情是否还存在未完成或已经失败的数据（新建质检任务和开始质检任务）
                        Integer taskId = resultList.get(0).getTaskId();
                        if(taskDetailManageService.getTaskDetailByQCStatus(taskId,BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FINISH)){
                            taskManageService.updateTaskById(new TaskDTO().setId(taskId)
                                    .setAiQcStatus(BusinessConstants.TaskConstants.AI_TASK_STATUS_FINISH)
                                    .setAiQcFinishTime(LocalDateTime.now()));
                        }
                    }
                    log.info("累计处理任务{}条", resultList.size());
                })
                .exceptionally(ex -> {
                    // 处理整个链中的异常
                    log.error("批量处理过程中发生错误: {}", ex.getMessage());
                    return null;
                });
        log.info("DialBatchQualityCheckListener处理完成");
    }
}
