package com.mjoys.smart.core.config;

import com.mjoys.smart.common.constants.BusinessConstants;
import com.mjoys.smart.core.entity.TaskDetailEntity;
import com.mjoys.smart.core.entity.TaskEntity;
import com.mjoys.smart.core.service.biz.TaskManageService;
import com.mjoys.smart.core.service.db.TaskDetailService;
import com.mjoys.smart.entity.AnnouncementSubmit;
import com.mjoys.smart.feign.FieldMetadataFeignClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
@Slf4j
public class CustomRejectedHandler implements RejectedExecutionHandler {
    private TaskManageService taskManageService;

    private TaskDetailService taskDetailService;

    private FieldMetadataFeignClient fieldMetadataFeignClient;

    public CustomRejectedHandler(TaskManageService taskManageService, TaskDetailService taskDetailService, FieldMetadataFeignClient fieldMetadataFeignClient) {
        this.taskManageService = taskManageService;
        this.taskDetailService = taskDetailService;
        this.fieldMetadataFeignClient = fieldMetadataFeignClient;
    }
    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
        // 尝试从可能的 CompletableFuture.AsyncRun 中提取内部任务
        if (r == null) {
            return ;
        }
        Class<?> rClass = r.getClass();
        // 判断是否是 CompletableFuture 的内部类 AsyncRun（通过类名特征）
        if (!rClass.getName().contains("java.util.concurrent.CompletableFuture")) {
            return;
        }
        try {
            // 反射获取内部任务字段（JDK8 中通常是 "fn"，其他版本可能是 "task" 等，需根据实际环境调整）
            Field innerRunnableField = findInnerRunnableField(rClass);
            if (innerRunnableField == null) {
                return;
            }
            innerRunnableField.setAccessible(true);
            Object innerRunnable = innerRunnableField.get(r);
            // 检查内部任务是否为 ContextAwareRunnable
            if (!(innerRunnable instanceof ContextAwareRunnable)) {
                return;
            }
            ContextAwareRunnable contextRunnable = (ContextAwareRunnable) innerRunnable;

            // 处理任务ID逻辑（暂停质检任务）
            if (contextRunnable.getTaskIds() != null && !contextRunnable.getTaskIds().isEmpty()) {
                List<Integer> taskIds = contextRunnable.getTaskIds();
                List<TaskEntity> taskByTaskIdList = taskManageService.getTaskByTaskIdList(taskIds);
                taskByTaskIdList.stream().forEach(task ->{
                    taskManageService.stopTask(task.getId(), task.getQcType());
                    AnnouncementSubmit announcementSubmit = getAnnouncementSubmit();
                    announcementSubmit.setContent("因资源不足导致质检任务"+task.getTaskName()+"被迫暂停,待资源充足可点击开启按钮继续执行");
                    announcementSubmit.setUser_role_ids(task.getUserId().toString());
                    fieldMetadataFeignClient.submitAnnouncement(announcementSubmit, BusinessConstants.SecurityConstants.FROM_IN);
                });

            } else if (contextRunnable.getTaskDetail() != null) {
                // 修改任务详情
                Long taskDetails = contextRunnable.getTaskDetail();
                TaskDetailEntity taskDetailEntity = taskDetailService.getById(taskDetails);
                TaskEntity task = taskManageService.getTaskById(taskDetailEntity.getTaskId());
                taskDetailService.updateById(new TaskDetailEntity().setId(taskDetails).setQcAiStatus(BusinessConstants.TaskDetailConstants.AI_QC_STATUS_FAIL));
                AnnouncementSubmit announcementSubmit = getAnnouncementSubmit();
                announcementSubmit.setContent("因资源不足导致质检任务"+task.getTaskName()+"中的任务详情"+taskDetailEntity.getId()+"执行失败,待资源充足可点击重试按钮");
                announcementSubmit.setUser_role_ids(task.getUserId().toString());
                fieldMetadataFeignClient.submitAnnouncement(announcementSubmit, BusinessConstants.SecurityConstants.FROM_IN);
            }
        } catch (Exception e) {
            // 反射失败（如JDK版本差异导致字段名变化），记录日志不中断流程
            log.warn("提取 CompletableFuture 内部任务失败", e);
        }
        // 保留原日志记录逻辑
        log.warn("Task rejected from executor1: {}", r);
        log.warn("线程池任务队列已满，任务被拒绝执行。当前活跃线程数：{}，队列大小：{}，线程池：{}",
                executor.getActiveCount(), executor.getQueue().size(), executor.getThreadFactory());
    }
    private AnnouncementSubmit getAnnouncementSubmit() {
        AnnouncementSubmit announcementSubmit = new AnnouncementSubmit();
        announcementSubmit.setType(1);
        announcementSubmit.setTime_create(LocalDateTime.now());
        announcementSubmit.setTitle("告警通知");
        return announcementSubmit;
    }

    /**
     * 尝试查找 AsyncRun 内部存储原始任务的字段（兼容不同JDK版本）
     */
    private Field findInnerRunnableField(Class<?> asyncRunClass) {
        // 常见的内部任务字段名（根据JDK源码调整，可补充其他可能的字段名）
        String[] possibleFieldNames = {"fn", "task", "runnable"};
        for (String fieldName : possibleFieldNames) {
            try {
                return asyncRunClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // 字段不存在，尝试下一个
                continue;
            }
        }
        return null;
    }
}