-- =============================================================================
-- 仅为「陈志远 / P2024001」写入用药提醒演示数据（与当前后端实例表结构一致）
-- 用法：在已初始化规则库的前提下执行本脚本（可与 seed.sql §13 互换）。
-- mysql -u... -p slow_disease < database/czh_yuan_medication_reminders.sql
-- =============================================================================

USE `slow_disease`;
SET NAMES utf8mb4;

SET @pid := (SELECT `id` FROM `patient` WHERE `patient_no` = 'P2024001' LIMIT 1);

DELETE FROM `medication_reminder_instance`
WHERE `patient_id` <=> @pid AND `cycle_id` LIKE 'demo-czh-%';

-- ---------- 待处理（remind_status = 1）----------
INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-exp', 1,
       DATE_ADD(NOW(6), INTERVAL 3 HOUR), DATE_SUB(NOW(6), INTERVAL 3 MINUTE),
       1, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压晨起用药规则'
WHERE p.`patient_no` = 'P2024001';

INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-due', 1,
       DATE_SUB(NOW(6), INTERVAL 40 MINUTE), DATE_SUB(NOW(6), INTERVAL 35 MINUTE),
       1, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压晚间服药（厄贝沙坦）规则'
WHERE p.`patient_no` = 'P2024001';

INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-od', 1,
       DATE_SUB(NOW(6), INTERVAL 3 DAY), DATE_SUB(NOW(6), INTERVAL 3 DAY),
       1, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压早晚同服（比索洛尔）规则'
WHERE p.`patient_no` = 'P2024001';

-- 明日同小时两药（比索洛尔 + 氨氯地平），触发患者端「多药同服」提示
INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-pair-a', 1,
       CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 08:10:00') AS DATETIME(6)),
       DATE_SUB(NOW(6), INTERVAL 1 MINUTE),
       1, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压早晚同服（比索洛尔）规则'
WHERE p.`patient_no` = 'P2024001';

INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-pair-b', 1,
       CAST(CONCAT(DATE_ADD(CURDATE(), INTERVAL 1 DAY), ' 08:25:00') AS DATETIME(6)),
       DATE_SUB(NOW(6), INTERVAL 1 MINUTE),
       1, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压晨起用药规则'
WHERE p.`patient_no` = 'P2024001';

-- ---------- 历史（非待处理）----------
INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-h-yes', 1,
       DATE_SUB(NOW(6), INTERVAL 1 DAY), DATE_SUB(NOW(6), INTERVAL 1 DAY),
       2, 1, DATE_SUB(NOW(6), INTERVAL 20 HOUR), NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压晨起用药规则'
WHERE p.`patient_no` = 'P2024001';

INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-h-to', 1,
       DATE_SUB(NOW(6), INTERVAL 12 DAY), DATE_SUB(NOW(6), INTERVAL 12 DAY),
       3, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '高血压晚间服药（厄贝沙坦）规则'
WHERE p.`patient_no` = 'P2024001';

-- 冠心病专用规则若库中存在，则额外插入一条「历史超时」丰富医护端统计（可选）
INSERT INTO `medication_reminder_instance` (
  `rule_id`, `patient_id`, `cycle_id`, `attempt_index`,
  `due_time`, `sent_time`, `remind_status`, `taken_result`, `patient_submit_time`,
  `create_time`, `update_time`
)
SELECT r.`id`, p.`id`, 'demo-czh-h-asp-timeout', 1,
       DATE_SUB(NOW(6), INTERVAL 18 DAY), DATE_SUB(NOW(6), INTERVAL 18 DAY),
       3, NULL, NULL, NOW(6), NOW(6)
FROM `patient` p
INNER JOIN `medication_reminder_rule` r ON r.`rule_name` = '心脑血管晨间抗血小板（阿司匹林）规则'
WHERE p.`patient_no` = 'P2024001';
