ALTER TABLE `t_qc_task_detail_result`
    MODIFY COLUMN `exc_record` text DEFAULT NULL COMMENT '异常对话';
--向质检任务表添加任务完成时间字段
ALTER TABLE `t_qc_task`
    ADD COLUMN `finish_time` datetime DEFAULT NULL COMMENT '任务完成时间' AFTER `update_time`;