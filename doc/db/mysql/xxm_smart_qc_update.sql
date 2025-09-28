ALTER TABLE `t_qc_task_detail_result`
    MODIFY COLUMN `exc_record` text DEFAULT NULL COMMENT '异常对话';
--向质检任务表添加AI质检完成时间和人工质检完成时间字段
ALTER TABLE `t_qc_task`
    ADD COLUMN `ai_qc_finish_time` datetime DEFAULT NULL COMMENT 'AI质检完成时间';
ALTER TABLE `t_qc_task`
    ADD COLUMN `crm_qc_finish_time` datetime DEFAULT NULL COMMENT '人工质检完成时间';

ALTER TABLE `t_qc_task_detail`
    ADD COLUMN `ai_qc_finish_time` datetime DEFAULT NULL COMMENT 'AI质检完成时间',
    ADD COLUMN `manual_qc_finish_time` datetime DEFAULT NULL COMMENT '人工质检完成时间';