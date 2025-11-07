ALTER TABLE `xxm_smart_qc.t_qc_task_detail_result`
    MODIFY COLUMN `exc_record` text DEFAULT NULL COMMENT '异常对话';

-- 向质检任务表添加AI质检完成时间和人工质检完成时间字段
ALTER TABLE `xxm_smart_qc.t_qc_task`
    ADD COLUMN `ai_qc_finish_time` datetime DEFAULT NULL COMMENT 'AI质检完成时间';
ALTER TABLE `xxm_smart_qc.t_qc_task`
    ADD COLUMN `crm_qc_finish_time` datetime DEFAULT NULL COMMENT '人工质检完成时间';
-- 向质检任务表添加AI质检状态和人工质检状态字段
ALTER TABLE `xxm_smart_qc.t_qc_task`
    CHANGE `qc_status` `ai_qc_status` tinyint NOT NULL COMMENT 'AI质检状态0-未开始,1-进行中,2-已暂停,3-已完成',
    ADD `crm_qc_status` tinyint NOT NULL COMMENT '人工质检状态0-未开始，1-进行中，2-已暂停,3-已完成' AFTER `ai_qc_status`;
ALTER TABLE `xxm_smart_qc.t_qc_task_detail`
    ADD COLUMN `ai_qc_finish_time` datetime DEFAULT NULL COMMENT 'AI质检完成时间',
    ADD COLUMN `crm_qc_finish_time` datetime DEFAULT NULL COMMENT '人工质检完成时间';
-- 先删除原质检总结字段
ALTER TABLE `xxm_smart_qc.t_qc_task_detail`
DROP COLUMN `qc_comment`;

-- 新增AI质检总结和人工质检总结字段（放在原字段位置附近，保持结构合理性）
ALTER TABLE `xxm_smart_qc.t_qc_task_detail`
    ADD COLUMN `ai_qc_comment` text COMMENT 'AI质检总结' AFTER `qc_object`,
    ADD COLUMN `crm_qc_comment` text COMMENT '人工质检总结' AFTER `ai_qc_comment`;

-- 将创建人改为说话方
ALTER TABLE `xxm_smart_qc.t_qc_task_detail_result`
    CHANGE COLUMN `created_by` `speaker` tinyint NOT NULL COMMENT '说话方0-机器人 1-客户';

-- 添加任务编号字段
ALTER TABLE `xxm_smart_qc.t_qc_task`
    ADD COLUMN `task_number` VARCHAR(50) NOT NULL COMMENT '任务编号'
AFTER `id`;