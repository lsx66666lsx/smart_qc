CREATE DATABASE IF NOT EXISTS xxm_workshop CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

use xxm_smart_qc;
DROP TABLE IF EXISTS `t_qc_model`;
CREATE TABLE t_qc_model
(
    `id`          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `model_code`  VARCHAR(50) NOT NULL COMMENT '模型ID(创建时间+当天数量)',
    `model_name`  VARCHAR(10) NOT NULL COMMENT '模型名称',
    `model_desc`  VARCHAR(500) COMMENT '模型说明',
    `model_type`  tinyint     NOT NULL DEFAULT 0 COMMENT '模型类型 0-AI质检，1-人工质检',
    `api_key`     VARCHAR(255)         DEFAULT NULL COMMENT '质检API Key',
    `is_deleted`  INT                  DEFAULT 0 COMMENT '是否删除，当值为0时，表示未删除，当值为非0时，表示已经删除',
    `created_by`  varchar(64) NOT NULL COMMENT '创建人',
    `create_time` DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`   varchar(64) NOT NULL COMMENT '更新人',
    `update_time` DATETIME             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `idx_model_code` (`model_code`),
    UNIQUE KEY `idx_model_name_status` (`model_name`,`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检模型表';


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

