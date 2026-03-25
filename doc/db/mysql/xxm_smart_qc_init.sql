-- 质检模型表
DROP TABLE IF EXISTS voice_robot.t_qc_model;
CREATE TABLE voice_robot.t_qc_model
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_name  VARCHAR(10) NOT NULL COMMENT '模型名称',
    model_desc  VARCHAR(500) COMMENT '模型说明',
    model_type  tinyint     NOT NULL DEFAULT 0 COMMENT '模型类型 0-AI质检，1-人工质检',
    api_key     VARCHAR(255)         DEFAULT NULL COMMENT '质检API Key',
    is_deleted  INT                  DEFAULT 0 COMMENT '是否删除，当值为0时，表示未删除，当值为非0时，表示已经删除',
    created_by  varchar(64) NOT NULL COMMENT '创建人',
    create_time DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   varchar(64) NOT NULL COMMENT '更新人',
    update_time DATETIME             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY idx_model_name_status (model_name,is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检模型表';

INSERT INTO voice_robot.t_qc_model
(id, model_name, model_desc, model_type, api_key, is_deleted, created_by, create_time, update_by, update_time)
VALUES
    (1, '合规质检', '对坐席的合规性、服务质量、产品介绍等方面对客服的综合服务的合规性检测', 0, 'app-Czjt0cWZyZiScBpxpscN54PI', 0, 'admin', NOW(), 'admin', NOW()),
    (2, '营销意向', '对客户的沟通对话，判断客户是否有购买的意向，标记客户营销意向', 0, 'app-SdXPeAefxj7Leu0QFI04H4uJ', 0, 'admin', NOW(), 'admin', NOW()),
    (3, '投诉倾向', '对客户的沟通对话，判断客户是否有投诉骂人倾向', 0, 'app-ilLCWvgEhSQL63Ty1cI5WM6J', 0, 'admin', NOW(), 'admin', NOW()),
    (4, '合规质检（人工）', '人工质检', 1, NULL, 0, 'admin', NOW(), 'admin', NOW());

-- 质检规则表
DROP TABLE IF EXISTS voice_robot.t_qc_rule;
CREATE TABLE voice_robot.t_qc_rule
(
    id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id    INT         NOT NULL COMMENT '关联 质检模型表 的主键ID',
    rule_code   VARCHAR(10) NOT NULL COMMENT '质检规则编号(例如A1,A2)',
    rule_name   VARCHAR(10) NOT NULL COMMENT '质检规则名称',
    rule_desc   VARCHAR(500) COMMENT '质检规则说明',
    rule_tags   VARCHAR(255) COMMENT '质检规则标签（存储多个标签，可用逗号分隔等方式）',
    is_deleted  INT      DEFAULT 0 COMMENT '是否删除，当值为0时，表示未删除，当值为非0时，表示已经删除',
    created_by  varchar(64) NOT NULL COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   varchar(64) NOT NULL COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    UNIQUE KEY idx_model_rule_code (model_id, rule_code, is_deleted),
    UNIQUE KEY idx_model_rule_name (model_id, rule_name, is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检规则表';

INSERT INTO voice_robot.t_qc_rule
(id, model_id, rule_code, rule_name, rule_desc, rule_tags, is_deleted, created_by, create_time, update_by, update_time)
VALUES
    (1, 1, 'B1', '合规性质检', '触发条件：出现银保监规定的消保禁用词（如"必须"、"绝对保证"、"最终解释权"等)', 'test2', 1, 'admin', NOW(), 'admin', NOW()),
    (2, 2, 'H1', '有意向', '客户明确表示有意向；示例：客户表达“我愿意办”“有兴趣”“可以办理”等；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (3, 1, 'A1', '产品介绍错误', '产品利率、产品收益、产品有效期等相关信息讲解错误。', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (4, 1, 'A4', '骂人', '客服存在骂人行为', 'XXXX,XXX', 14, 'admin', NOW(), 'admin', NOW()),
    (5, 2, 'H2', '愿意加企微', '客户是否表示愿意添加企业微信', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (6, 3, 'D1', '辱骂', '与客户发生正面冲突，出现辱骂、争吵、骚扰、摔电话等态度恶劣行为;', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (7, 1, 'A2', '提醒不全', '相关提醒不完整，遗漏、错误；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (8, 1, 'A3', '未正面回答', '客户咨询产品利率、收益、有效期等问题时未正面回答客户相关问题；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (9, 1, 'B1', '未确认客户身份', '未确认客户身份直接进行业务营销（客户表示为非本人，坐席仍进行营销）', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (10, 1, 'B2', '全部信息透露给客户', '念出客户的全部身份证号码、电话号码、或资产情况等', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (11, 3, 'D2', '胁迫', '使用胁迫、欺骗、误导等非正常手段促成业务办理；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (12, 3, 'D3', '不耐烦', '与客户沟通时出现不耐烦语气、讽刺用语；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (13, 3, 'D4', '情绪化', '客户拒绝时，语调升高，语速加快、未有结束语先于客户挂机；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (14, 3, 'D5', '抱怨', '同事未按静音键，录音中出现抱怨语句；录音中出现与营销无关言语如：聊天、唱歌、打呵欠等；', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (15, 2, 'H3', '主动办理', '客户主动提出到网点或线下办理业务', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (16, 2, 'H4', '后续联系', '客户表示以后可联系、预约具体时间', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (17, 4, 'A1', '产品介绍错误', '产品利率、产品收益、产品有效期等相关信息讲解错误。', NULL, 0, 'admin', NOW(), 'admin', NOW()),
    (18, 4, 'A2', '提醒不完整', '相关提醒不完整，遗漏、错误；', NULL, 0, 'admin', NOW(), 'admin', NOW());

-- 质检任务表
DROP TABLE IF EXISTS voice_robot.t_qc_task;
CREATE TABLE voice_robot.t_qc_task
(
    id            INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_number   VARCHAR(50) NOT NULL COMMENT '任务编号',
    task_name     VARCHAR(50) NOT NULL COMMENT '质检任务名称',
    model_id      INT         NOT NULL COMMENT '关联 质检模型表 的主键ID',
    task_des      text     DEFAULT NULL COMMENT '任务说明',
    qc_type       tinyint     NOT NULL COMMENT '质检类型0-AI质检,1-人工质检',
    qc_object     tinyint     NOT NULL COMMENT '质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音',
    ai_qc_status     tinyint     NOT NULL COMMENT 'AI质检状态0-未开始,1-进行中,2-已暂停,3-已完成',
    crm_qc_status     tinyint     NOT NULL COMMENT '人工质检状态0-未开始，1-进行中，2-已暂停,3-已完成',
    is_additional tinyint     NOT NULL COMMENT '是否追加数据',
    call_range    text     DEFAULT NULL COMMENT '已接通通话范围',
    user_id       INT         NOT NULL COMMENT '用户id(审核员)',
    created_by    varchar(64) NOT NULL COMMENT '创建人',
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    ai_qc_finish_time DATETIME DEFAULT NULL COMMENT 'AI质检完成时间',
    crm_qc_finish_time DATETIME DEFAULT NULL COMMENT '人工质检完成时间',
    UNIQUE KEY idx_task_name (task_name)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检任务表';

-- 质检任务详情表
DROP TABLE IF EXISTS voice_robot.t_qc_task_detail;
create table voice_robot.t_qc_task_detail
(
    id                   bigint PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id              INT         NOT NULL COMMENT '任务ID-关联质检任务表的主键ID',
    res_id               INT          default NULL COMMENT '通话记录ID',
    cust_receiver        varchar(255) default NULL COMMENT '分配坐席',
    qc_ai_status         tinyint      default 0 COMMENT 'AI质检状态 0-未完成，1-已失败,2-已完成（仅智能质检有效）',
    qc_crm_status        tinyint      default 0 COMMENT '人工质检状态 0-未完成，1-已完成',
    trigger_quality_rule varchar(255) Default NULL COMMENT '触发质检规则',
    is_manual_modified   tinyint      Default NULL COMMENT '人工是否修改0-未修改，1-已修改（NULL表示只有人工质检）',
    qc_type              tinyint     NOT NULL COMMENT '质检类型0-AI质检,1-人工质检',
    qc_object            tinyint     NOT NULL COMMENT '质检对象0-人机协同录音,1-人工外呼录音,2-手动上传录音',
    ai_qc_comment        text        DEFAULT NULL COMMENT 'AI质检总结',
    crm_qc_comment       text        DEFAULT NULL COMMENT '人工质检总结',
    created_by           varchar(64) NOT NULL COMMENT '创建人',
    create_time          DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time          DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    ai_qc_finish_time    DATETIME     DEFAULT NULL COMMENT 'AI质检完成时间',
    crm_qc_finish_time   DATETIME     DEFAULT NULL COMMENT '人工质检完成时间',
    KEY idx_qc_task_id (task_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检任务详情表';

-- 质检任务详情结果表
DROP TABLE IF EXISTS voice_robot.t_qc_task_detail_result;
CREATE TABLE voice_robot.t_qc_task_detail_result
(
    id             bigint PRIMARY KEY AUTO_INCREMENT COMMENT '主键id',
    task_id        INT         NOT NULL COMMENT '任务ID-关联质检任务表的主键ID',
    task_detail_id bigint      NOT NULL COMMENT '任务详情id',
    qc_result_type tinyint     NOT NULL COMMENT '质检结果类型0-AI质检,1-人工质检',
    rule_id        INT      Default NULL COMMENT '规则id',
    rule_code      VARCHAR(10) NOT NULL COMMENT '质检规则编号(例如A1,A2)',
    rule_desc      TEXT     DEFAULT NULL COMMENT '质检规则说明',
    exc_record     TEXT     DEFAULT NULL COMMENT '异常对话',
    comment        text     Default NULL COMMENT '质检备注',
    speaker        tinyint NOT NULL COMMENT '说话方0-机器人 1-客户',
    create_time    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    KEY idx_qc_task_id (task_id),
    KEY idx_qc_task_detail_id (task_detail_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='质检任务详情结果表';

-- 录音分析表
DROP TABLE IF EXISTS voice_robot.t_qc_record_analy;
CREATE TABLE voice_robot.t_qc_record_analy
(
    id             INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id        INT    NOT NULL COMMENT '任务ID-关联质检任务表的主键ID',
    task_detail_id bigint NOT NULL COMMENT '任务详情id',
    content        text COMMENT '录音内容',
    file_path      text COMMENT '本地录音地址',
    create_time    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_qc_task_id (task_id),
    KEY idx_qc_task_detail_id (task_detail_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='录音分析表';

-- 字段表
DROP TABLE IF EXISTS voice_robot.t_qc_field_metadata;
CREATE TABLE voice_robot.t_qc_field_metadata
(
    id                int PRIMARY KEY AUTO_INCREMENT COMMENT '字段ID',
    qc_object         tinyint      NOT NULL     COMMENT '质检对象：0-AI转人工，1-人工外呼',
    field_code        varchar(50)  DEFAULT NULL COMMENT '字段英文标识 (如 scene_id)',
    field_label_cn    varchar(50)  DEFAULT NULL COMMENT '字段中文名称 (如 场景编号)',
    field_type        int          DEFAULT NULL COMMENT '字段数据类型(STRING, NUMBER, DATE)',
    is_operable       tinyint(1)   DEFAULT NULL COMMENT '是否允许操作 0-不允许 1-允许',
    allowed_operators varchar(200) DEFAULT NULL COMMENT '允许的操作符 (逗号分隔，如 equals,not_equals,equals,greater_than,less_than,not_contains,contains)',
    description       varchar(200) DEFAULT NULL COMMENT '字段描述',
    create_time       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='字段表';

INSERT INTO voice_robot.t_qc_field_metadata (id,qc_object, field_code, field_label_cn, field_type,
                                             is_operable, allowed_operators, description)
VALUES
-- AI转人工(qc_object=0)相关的字段
(1,0, 'business_id', '场景', 2, 1, 'not_contains,contains', '场景'),
(2,0, 'show_name', 'AI外呼批次名称', 1, 1, 'equals', 'AI外呼批次'),
(3,0, 'bank_org', '机构编号', 2, 1, 'not_contains,contains', '机构编号'),
(4,0, 'cust_receiver', '坐席名称', 1, 1, 'not_contains,contains', 'AI转人工的坐席名称'),
(5,0, 'call_type', '通话类型', 2, 1, 'not_contains,contains', '通话类型2-AI转人工,3人工外呼'),
(6,0, 'call_time', '通话时长', 2, 1, 'greater_than,less_than', '通话时长'),
(7,0, 'round_count', '对话轮次', 2, 1, 'greater_than,less_than', '外呼对话轮次'),
(8,0, 'dail_time', '拨打时间', 3, 1, 'greater_than,less_than', '拨打时间'),
-- 人工外呼(qc_object=1)相关的字段
(9,1, 'biz_id', '场景', 2, 1, 'not_contains,contains', '场景'),
(10,1, 'cust_data_batch', '人工外呼批次名称', 1, 1, 'equals', '人工外呼批次名称'),
(11,1, 'org_code', '机构编号', 2, 1, 'not_contains,contains', '机构编号'),
(12,1, 'cust_receiver', '坐席名称', 1, 1, 'not_contains,contains', '坐席名称'),
(13,1, 'call_duration', '拨打时长', 2, 1, 'greater_than,less_than', '拨打时长'),
(14,1, 'call_time', '拨打时间', 3, 1, 'greater_than,less_than', '拨打时长');

-- 质检任务规则组表
DROP TABLE IF EXISTS voice_robot.t_qc_task_condition_group;
CREATE TABLE voice_robot.t_qc_task_condition_group
(
    id          int PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id     int NOT NULL COMMENT '关联质检任务表的ID',
    priority    int      DEFAULT NULL COMMENT '组优先级（用于排序）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_qc_task_id (task_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='质检任务规则组表';

-- 质检任务规则表
DROP TABLE IF EXISTS voice_robot.t_qc_task_condition;
CREATE TABLE voice_robot.t_qc_task_condition
(
    id                 int PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    condition_group_id int         NOT NULL COMMENT '关联质检任务规则组表的主键ID',
    priority           int      DEFAULT NULL COMMENT '组优先级（用于排序）',
    field_id           int         NOT NULL COMMENT '字段ID (关联元数据表)',
    operator           varchar(50) NOT NULL COMMENT '操作符 (如 equals,not_equals,contains,not_contains)',
    value              text        NOT NULL COMMENT '匹配值',
    create_time        DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_condition_group_id (condition_group_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='质检任务规则组表';

