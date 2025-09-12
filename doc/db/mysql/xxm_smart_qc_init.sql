CREATE DATABASE IF NOT EXISTS xxm_workshop CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

use xxm_smart_qc;
-- 质检模型表
DROP TABLE IF EXISTS `t_qc_model`;
CREATE TABLE t_qc_model
(
    `id`          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `model_name`  VARCHAR(10) NOT NULL COMMENT '模型名称',
    `model_desc`  VARCHAR(500) COMMENT '模型说明',
    `model_type`  tinyint     NOT NULL DEFAULT 0 COMMENT '模型类型 0-AI质检，1-人工质检',
    `api_key`     VARCHAR(255)         DEFAULT NULL COMMENT '质检API Key',
    `is_deleted`  INT                  DEFAULT 0 COMMENT '是否删除，当值为0时，表示未删除，当值为非0时，表示已经删除',
    `created_by`  varchar(64) NOT NULL COMMENT '创建人',
    `create_time` DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`   varchar(64) NOT NULL COMMENT '更新人',
    `update_time` DATETIME             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `idx_model_name_status` (`model_name`,`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检模型表';

-- 质检规则表
DROP TABLE IF EXISTS `t_qc_rule`;
CREATE TABLE t_qc_rule
(
    `id`          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `model_id`    INT         NOT NULL COMMENT '关联 质检模型表 的主键ID',
    `rule_code`   VARCHAR(10) NOT NULL COMMENT '质检规则编号(例如A1,A2)',
    `rule_name`   VARCHAR(10) NOT NULL COMMENT '质检规则名称',
    `rule_desc`   VARCHAR(500) COMMENT '质检规则说明',
    `rule_tags`   VARCHAR(255) COMMENT '质检规则标签（存储多个标签，可用逗号分隔等方式）',
    `is_deleted`  INT      DEFAULT 0 COMMENT '是否删除，当值为0时，表示未删除，当值为非0时，表示已经删除',
    `created_by`  varchar(64) NOT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`   varchar(64) NOT NULL COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    UNIQUE KEY `idx_model_rule_code` (`model_id`, `rule_code`, `is_deleted`),
    UNIQUE KEY `idx_model_rule_name` (`model_id`, `rule_name`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检规则表';

-- 质检任务表
DROP TABLE IF EXISTS `t_qc_task`;
CREATE TABLE t_qc_task
(
    `id`            INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `task_name`     VARCHAR(50) NOT NULL COMMENT '质检任务名称',
    `model_id`      INT         NOT NULL COMMENT '关联 质检模型表 的主键ID',
    `task_des`      text     DEFAULT NULL COMMENT '任务说明',
    `qc_type`       tinyint     NOT NULL COMMENT '质检类型0-AI质检,1-人工质检',
    `qc_object`     tinyint     NOT NULL COMMENT '质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音',
    `qc_status`     tinyint     NOT NULL COMMENT '质检状态0-未开始,1-进行中,2-已暂停,3-已完成',
    `is_additional` tinyint     NOT NULL COMMENT '是否追加数据',
    `call_range`    text     DEFAULT NULL COMMENT '已接通通话范围',
    `user_id`       INT         NOT NULL COMMENT '用户id(审核员)',
    `created_by`    varchar(64) NOT NULL COMMENT '创建人',
    `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `idx_task_name` (`task_name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检任务表';

-- 质检任务详情表
DROP TABLE IF EXISTS `t_qc_task_detail`;
create table t_qc_task_detail
(
    `id`                   bigint PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `task_id`              INT         NOT NULL COMMENT '任务ID-关联质检任务表的主键ID',
    `res_id`               INT          default NULL COMMENT '通话记录ID',
    `cust_receiver`        varchar(255) default NULL COMMENT '分配坐席',
    `qc_ai_status`         tinyint      default 0 COMMENT 'AI质检状态 0-未完成，1-已失败,2-已完成（仅智能质检有效）',
    `qc_crm_status`        tinyint      default 0 COMMENT '人工质检状态 0-未完成，1-已完成',
    `trigger_quality_rule` varchar(255) Default NULL COMMENT '触发质检规则',
    `is_manual_modified`   tinyint      Default NULL COMMENT '人工是否修改0-未修改，1-已修改（NULL表示只有人工质检）',
    `qc_type`              tinyint     NOT NULL COMMENT '质检类型0-AI质检,1-人工质检',
    `qc_object`            tinyint     NOT NULL COMMENT '质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音',
    `qc_comment`           text         default null COMMENT '质检总结',
    `created_by`           varchar(64) NOT NULL COMMENT '创建人',
    `create_time`          DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`          DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    KEY idx_qc_task_id (task_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检任务详情表';

-- 质检任务详情结果表
DROP TABLE IF EXISTS `t_qc_task_detail_result`;
CREATE TABLE t_qc_task_detail_result
(
    `id`             bigint PRIMARY KEY AUTO_INCREMENT COMMENT '主键id',
    `task_id`        INT         NOT NULL COMMENT '任务ID-关联质检任务表的主键ID',
    `task_detail_id` bigint      NOT NULL COMMENT '任务详情id',
    `qc_result_type` tinyint     NOT NULL COMMENT '质检结果类型0-AI质检,1-人工质检',
    `rule_id`        INT      Default NULL COMMENT '规则id',
    `rule_code`      VARCHAR(10) NOT NULL COMMENT '质检规则编号(例如A1,A2)',
    `rule_desc`      TEXT     DEFAULT NULL COMMENT '质检规则说明',
    `exc_record`     TEXT        NOT NULL COMMENT '异常对话',
    `comment`        text     Default NULL COMMENT '质检备注',
    `created_by`     varchar(64) NOT NULL COMMENT '创建人',
    `create_time`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    KEY idx_qc_task_id (task_id),
    KEY idx_qc_task_detail_id (task_detail_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检任务详情结果表';

-- 录音分析表
DROP TABLE IF EXISTS `t_qc_record_analy`;
CREATE TABLE t_qc_record_analy
(
    `id`             INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `task_id`        INT    NOT NULL COMMENT '任务ID-关联质检任务表的主键ID',
    `task_detail_id` bigint NOT NULL COMMENT '任务详情id',
    `content`        text COMMENT '录音内容',
    `file_path`      text COMMENT '本地录音地址',
    `create_time`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_qc_task_id (task_id),
    KEY idx_qc_task_detail_id (task_detail_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='录音分析表';

-- 字段表
DROP TABLE IF EXISTS `t_qc_field_metadata`;
CREATE TABLE `t_qc_field_metadata`
(
    `id`                int PRIMARY KEY AUTO_INCREMENT COMMENT '字段ID',
    `qc_object`         tinyint      NOT NULL     COMMENT '质检对象：0-AI转人工，1-人工外呼',
    `field_code`        varchar(50)  DEFAULT NULL COMMENT '字段英文标识 (如 scene_id)',
    `field_label_cn`    varchar(50)  DEFAULT NULL COMMENT '字段中文名称 (如 场景编号)',
    `field_type`        int          DEFAULT NULL COMMENT '字段数据类型(STRING, NUMBER, DATE)',
    `is_operable`       tinyint(1)   DEFAULT NULL COMMENT '是否允许操作 0-不允许 1-允许',
    `allowed_operators` varchar(200) DEFAULT NULL COMMENT '允许的操作符 (逗号分隔，如 equals,not_equals,equals,greater_than,less_than,not_contains,contains)',
    `description`       varchar(200) DEFAULT NULL COMMENT '字段描述',
    `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='字段表';

INSERT INTO `t_qc_field_metadata` (`qc_object`, `field_code`, `field_label_cn`, `field_type`,
                                   `is_operable`, `allowed_operators`, `description`)
VALUES
-- AI转人工(qc_object=0)相关的字段
(0, 'business_id', '场景id', 2, 1, 'not_contains,contains', '场景'),
(0, 'data_source_batch', 'AI外呼批次名称', 1, 1, 'equals', 'AI外呼批次'),
(0, 'bank_org', '机构编号', 2, 1, 'not_contains,contains', '机构编号'),
(0, 'cust_receiver', '坐席名称', 1, 1, 'not_contains,contains', 'AI转人工的坐席名称'),
(0, 'call_type', '通话类型', 2, 1, 'not_contains,contains', '通话类型2-AI转人工,3人工外呼'),
(0, 'call_time', '通话时长', 2, 1, 'greater_than,less_than', '通话时长'),
(0, 'round_count', '对话轮次', 2, 1, 'greater_than,less_than', '外呼对话轮次'),
(0, 'dail_time', '拨打时间', 3, 1, 'greater_than,less_than', '拨打时间'),
-- 人工外呼(qc_object=1)相关的字段
(1, 'biz_id', '场景id', 2, 1, 'not_contains,contains', '场景'),
(1, 'cust_data_batch', '人工外呼批次名称', 1, 1, 'equals', '人工外呼批次名称'),
(1, 'org_code', '机构编号', 2, 1, 'not_contains,contains', '机构编号'),
(1, 'cust_receiver', '坐席名称', 1, 1, 'not_contains,contains', '坐席名称'),
(1, 'call_duration', '拨打时长', 2, 1, 'greater_than,less_than', '拨打时长'),
(1, 'call_time', '拨打时间', 3, 1, 'greater_than,less_than', '拨打时长');

-- 质检任务规则组表
DROP TABLE IF EXISTS `t_qc_task_condition_group`;
CREATE TABLE `t_qc_task_condition_group`
(
    `id`          int PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `task_id`     int NOT NULL COMMENT '关联质检任务表的ID',
    `priority`    int      DEFAULT NULL COMMENT '组优先级（用于排序）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_qc_task_id (task_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='质检任务规则组表';

-- 质检任务规则表
DROP TABLE IF EXISTS `t_qc_task_condition`;
CREATE TABLE `t_qc_task_condition`
(
    `id`                 int PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `condition_group_id` int         NOT NULL COMMENT '关联质检任务规则组表的主键ID',
    `priority`           int      DEFAULT NULL COMMENT '组优先级（用于排序）',
    `field_id`           int         NOT NULL COMMENT '字段ID (关联元数据表)',
    `operator`           varchar(50) NOT NULL COMMENT '操作符 (如 equals,not_equals,contains,not_contains)',
    `value`              text        NOT NULL COMMENT '匹配值',
    `create_time`        DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_condition_group_id (condition_group_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='质检任务规则组表';


