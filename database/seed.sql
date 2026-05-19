-- =============================================================================
-- seed.sql — 演示数据与维护（合并自原 03～07，执行顺序已固定）
-- 03 管理端演示种子 → 04 患者端健康数据 → 05 可选扩容 → 06 登录补丁 → 07 维护
-- 若不需要「扩容」大数据量：删除本文件中标记为「— 开始 05 扩容」至「— 结束 05 扩容」之间的段落。
-- =============================================================================

-- ========== 原 03_seed_follow_up.sql ==========
-- ============================================
-- 居家康复和远程随访管理平台 - 管理端功能补充数据
-- ============================================
-- 说明：
-- 1. 本脚本用于补充管理端功能测试数据
-- 2. 包含：随访记录、随访计划、健康数据、风控评估、健康知识等
-- 3. 执行前请确保已执行 database/schema.sql（或 database/init.sql / init_core.sql 后再单独执行本文件）
-- 4. 本脚本使用 ON DUPLICATE KEY UPDATE，可安全重复执行
-- ============================================

USE `slow_disease`;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 一、获取基础数据ID（动态获取）
-- ============================================
SET @patient1_id = (SELECT id FROM patient WHERE patient_no = 'P2024001' LIMIT 1);
SET @patient2_id = (SELECT id FROM patient WHERE patient_no = 'P2024002' LIMIT 1);
SET @patient3_id = (SELECT id FROM patient WHERE patient_no = 'P2024003' LIMIT 1);
SET @patient4_id = (SELECT id FROM patient WHERE patient_no = 'P2024004' LIMIT 1);
SET @patient5_id = (SELECT id FROM patient WHERE patient_no = 'P2024005' LIMIT 1);

SET @doctor1_id = (SELECT id FROM doctor WHERE doctor_no = 'D001' LIMIT 1);
SET @doctor2_id = (SELECT id FROM doctor WHERE doctor_no = 'D002' LIMIT 1);

SET @disease1_id = (SELECT id FROM disease_type WHERE disease_code = 'HT001' LIMIT 1);
SET @disease2_id = (SELECT id FROM disease_type WHERE disease_code = 'DM001' LIMIT 1);
-- 额外病种ID（用于补齐更真实的用药场景模板/规则）
SET @disease3_id = (SELECT id FROM disease_type WHERE disease_code = 'CHD001' LIMIT 1);
SET @disease4_id = (SELECT id FROM disease_type WHERE disease_code = 'CKD001' LIMIT 1);
SET @disease5_id = (SELECT id FROM disease_type WHERE disease_code = 'COPD001' LIMIT 1);

SET @record1_id = (SELECT id FROM patient_record WHERE patient_id = @patient1_id LIMIT 1);
SET @record2_id = (SELECT id FROM patient_record WHERE patient_id = @patient2_id LIMIT 1);
SET @record3_id = (SELECT id FROM patient_record WHERE patient_id = @patient3_id LIMIT 1);
SET @record4_id = (SELECT id FROM patient_record WHERE patient_id = @patient4_id LIMIT 1);
SET @record5_id = (SELECT id FROM patient_record WHERE patient_id = @patient5_id LIMIT 1);

-- ============================================
-- 二、插入随访记录数据（10条）
-- ============================================
INSERT INTO `follow_up_record` (
    `patient_record_id`, `follow_up_date`, `follow_up_method`, `doctor_id`,
    `chief_complaint`, `present_illness`, `physical_examination`, `auxiliary_examination`,
    `diagnosis`, `treatment_plan`, `medical_advice`, `lifestyle_guidance`,
    `next_follow_up_date`, `follow_up_result`, `remark`, `create_time`, `update_time`
) VALUES
-- 患者1的随访记录（高血压）
(@record1_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 1, @doctor1_id,
 '血压控制良好，偶有轻微头痛', '患者自述近期血压稳定，按时服药', '血压：130/85mmHg，心率：72次/分', '血常规、尿常规正常',
 '原发性高血压，控制良好', '继续服用降压药，每日一次', '注意低盐饮食，适量运动', '建议每日步行30分钟，控制体重',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '患者依从性好', NOW(), NOW()),

(@record1_id, DATE_SUB(NOW(), INTERVAL 60 DAY), 2, @doctor1_id,
 '电话随访，患者自述情况良好', '血压稳定，无不适症状', '电话询问：血压正常，无异常', NULL,
 '原发性高血压，稳定', '继续当前治疗方案', '保持良好生活习惯', '注意监测血压',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '电话随访记录', NOW(), NOW()),

-- 患者2的随访记录（糖尿病）
(@record2_id, DATE_SUB(NOW(), INTERVAL 25 DAY), 1, @doctor2_id,
 '血糖控制稳定，无不适', '患者自述血糖监测正常，按时用药', '血压：125/80mmHg，血糖：6.2mmol/L', '糖化血红蛋白：6.5%',
 '2型糖尿病，控制良好', '继续服用降糖药，监测血糖', '控制饮食，适量运动', '建议低糖饮食，每日监测血糖',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '血糖控制良好', NOW(), NOW()),

(@record2_id, DATE_SUB(NOW(), INTERVAL 55 DAY), 1, @doctor2_id,
 '血糖略有波动', '患者自述餐后血糖偶尔偏高', '血压：128/82mmHg，血糖：7.8mmol/L', '糖化血红蛋白：6.8%',
 '2型糖尿病，血糖波动', '调整用药剂量，加强监测', '严格控制饮食', '建议餐后2小时监测血糖',
 DATE_ADD(NOW(), INTERVAL 20 DAY), 2, '需要加强血糖监测', NOW(), NOW()),

-- 患者3的随访记录（高血压）
(@record3_id, DATE_SUB(NOW(), INTERVAL 40 DAY), 1, @doctor1_id,
 '偶有头晕，血压偏高', '患者自述近期偶有头晕症状', '血压：145/95mmHg，心率：78次/分', '心电图正常',
 '高血压初期，需要调整', '增加用药剂量，加强监测', '低盐饮食，控制体重', '建议每日监测血压，记录数据',
 DATE_ADD(NOW(), INTERVAL 20 DAY), 2, '需要调整治疗方案', NOW(), NOW()),

-- 患者4的随访记录（糖尿病）
(@record4_id, DATE_SUB(NOW(), INTERVAL 15 DAY), 1, @doctor2_id,
 '血糖波动较大，视力模糊', '患者自述血糖控制不佳，视力下降', '血压：135/88mmHg，血糖：9.5mmol/L', '眼底检查：轻度病变',
 '2型糖尿病，血糖控制不佳', '调整用药方案，加强监测', '严格控制饮食，监测血糖', '建议眼科复查，控制血糖',
 DATE_ADD(NOW(), INTERVAL 10 DAY), 3, '需要紧急调整治疗方案', NOW(), NOW()),

(@record4_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 2, @doctor2_id,
 '电话随访，血糖控制改善', '患者自述血糖监测有所改善', '电话询问：血糖监测正常', NULL,
 '2型糖尿病，控制改善', '继续当前治疗方案', '保持良好生活习惯', '继续监测血糖',
 DATE_ADD(NOW(), INTERVAL 15 DAY), 2, '电话随访记录', NOW(), NOW()),

-- 患者5的随访记录（高血压）
(@record5_id, DATE_SUB(NOW(), INTERVAL 20 DAY), 1, @doctor1_id,
 '胸闷，血压偏高', '患者自述近期有胸闷症状', '血压：150/100mmHg，心率：82次/分', '心电图：ST段轻度改变',
 '高血压，需要调整用药', '调整用药方案，加强监测', '低盐饮食，控制体重，避免劳累', '建议定期复查心电图',
 DATE_ADD(NOW(), INTERVAL 15 DAY), 3, '需要密切监测', NOW(), NOW()),

(@record5_id, DATE_SUB(NOW(), INTERVAL 50 DAY), 1, @doctor1_id,
 '血压控制良好', '患者自述血压稳定，无不适', '血压：135/88mmHg，心率：75次/分', '各项检查正常',
 '原发性高血压，控制良好', '继续当前治疗方案', '保持良好生活习惯', '建议定期监测血压',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '控制良好', NOW(), NOW()),

(@record1_id, DATE_SUB(NOW(), INTERVAL 10 DAY), 4, @doctor1_id,
 '网络随访，情况良好', '患者通过系统反馈情况良好', '网络询问：血压正常，无异常', NULL,
 '原发性高血压，稳定', '继续当前治疗方案', '保持良好生活习惯', '建议定期监测',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '网络随访记录', NOW(), NOW())

ON DUPLICATE KEY UPDATE `update_time`=NOW();

-- ============================================
-- 三、插入随访计划数据（8条）
-- ============================================
INSERT INTO `follow_up_plan` (
    `patient_record_id`, `plan_name`, `plan_type`, `start_date`, `end_date`,
    `frequency`, `next_follow_up_date`, `doctor_id`, `plan_status`,
    `auto_generate_task`, `description`, `create_time`, `update_time`
) VALUES
-- 患者1的随访计划
(@record1_id, '高血压定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY),
 30, DATE_ADD(NOW(), INTERVAL 30 DAY), @doctor1_id, 1,
 1, '每月定期随访，监测血压控制情况', NOW(), NOW()),

-- 患者2的随访计划
(@record2_id, '糖尿病定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_ADD(NOW(), INTERVAL 120 DAY),
 30, DATE_ADD(NOW(), INTERVAL 30 DAY), @doctor2_id, 1,
 1, '每月定期随访，监测血糖控制情况', NOW(), NOW()),

(@record2_id, '糖尿病专项检查计划', 3, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY),
 90, DATE_ADD(NOW(), INTERVAL 90 DAY), @doctor2_id, 1,
 1, '每季度进行糖化血红蛋白等专项检查', NOW(), NOW()),

-- 患者3的随访计划
(@record3_id, '高血压定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY),
 30, DATE_ADD(NOW(), INTERVAL 20 DAY), @doctor1_id, 1,
 1, '每月定期随访，监测血压', NOW(), NOW()),

-- 患者4的随访计划
(@record4_id, '糖尿病紧急随访计划', 2, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY),
 15, DATE_ADD(NOW(), INTERVAL 10 DAY), @doctor2_id, 1,
 1, '血糖控制不佳，需要加强随访', NOW(), NOW()),

(@record4_id, '糖尿病定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY),
 30, DATE_ADD(NOW(), INTERVAL 15 DAY), @doctor2_id, 1,
 1, '每月定期随访，监测血糖', NOW(), NOW()),

-- 患者5的随访计划
(@record5_id, '高血压定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY),
 30, DATE_ADD(NOW(), INTERVAL 15 DAY), @doctor1_id, 1,
 1, '每月定期随访，监测血压', NOW(), NOW()),

(@record5_id, '高血压专项检查计划', 3, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_ADD(NOW(), INTERVAL 45 DAY),
 60, DATE_ADD(NOW(), INTERVAL 60 DAY), @doctor1_id, 1,
 1, '每2个月进行心电图等专项检查', NOW(), NOW())

ON DUPLICATE KEY UPDATE `update_time`=NOW();

-- ============================================
-- 四、插入随访任务数据（12条）
-- ============================================
-- 获取随访计划ID
SET @plan1_id = (SELECT id FROM follow_up_plan WHERE patient_record_id = @record1_id AND plan_name = '高血压定期随访计划' LIMIT 1);
SET @plan2_id = (SELECT id FROM follow_up_plan WHERE patient_record_id = @record2_id AND plan_name = '糖尿病定期随访计划' LIMIT 1);
SET @plan3_id = (SELECT id FROM follow_up_plan WHERE patient_record_id = @record2_id AND plan_name = '糖尿病专项检查计划' LIMIT 1);
SET @plan4_id = (SELECT id FROM follow_up_plan WHERE patient_record_id = @record4_id AND plan_name = '糖尿病紧急随访计划' LIMIT 1);

INSERT INTO `follow_up_task` (
    `follow_up_plan_id`, `patient_record_id`, `task_date`, `task_type`,
    `doctor_id`, `task_status`, `priority`, `description`,
    `apply_status`, `create_time`
) VALUES
-- 待执行的任务
(@plan1_id, @record1_id, DATE_ADD(NOW(), INTERVAL 5 DAY), 1,
 @doctor1_id, 1, 2, '定期电话随访', 4, NOW()),

(@plan2_id, @record2_id, DATE_ADD(NOW(), INTERVAL 7 DAY), 1,
 @doctor2_id, 1, 2, '定期电话随访', 4, NOW()),

(@plan4_id, @record4_id, DATE_ADD(NOW(), INTERVAL 3 DAY), 1,
 @doctor2_id, 1, 4, '紧急电话随访', 4, NOW()),

-- 执行中的任务
(@plan1_id, @record1_id, DATE_SUB(NOW(), INTERVAL 2 DAY), 1,
 @doctor1_id, 2, 2, '定期电话随访', 4, NOW()),

(@plan2_id, @record2_id, DATE_SUB(NOW(), INTERVAL 1 DAY), 1,
 @doctor2_id, 2, 2, '定期电话随访', 4, NOW()),

-- 已完成的任务（关联随访记录）
((SELECT id FROM follow_up_plan WHERE patient_record_id = @record1_id LIMIT 1), @record1_id, DATE_SUB(NOW(), INTERVAL 10 DAY), 1,
 @doctor1_id, 3, 2, '定期电话随访', 4, NOW()),

((SELECT id FROM follow_up_plan WHERE patient_record_id = @record2_id LIMIT 1), @record2_id, DATE_SUB(NOW(), INTERVAL 25 DAY), 1,
 @doctor2_id, 3, 2, '定期电话随访', 4, NOW()),

((SELECT id FROM follow_up_plan WHERE patient_record_id = @record3_id LIMIT 1), @record3_id, DATE_SUB(NOW(), INTERVAL 40 DAY), 1,
 @doctor1_id, 3, 2, '定期电话随访', 4, NOW()),

((SELECT id FROM follow_up_plan WHERE patient_record_id = @record4_id LIMIT 1), @record4_id, DATE_SUB(NOW(), INTERVAL 15 DAY), 1,
 @doctor2_id, 3, 3, '紧急电话随访', 4, NOW()),

((SELECT id FROM follow_up_plan WHERE patient_record_id = @record5_id LIMIT 1), @record5_id, DATE_SUB(NOW(), INTERVAL 20 DAY), 1,
 @doctor1_id, 3, 2, '定期电话随访', 4, NOW()),

-- 需要患者审核的任务（上门随访）
(@plan1_id, @record1_id, DATE_ADD(NOW(), INTERVAL 10 DAY), 3,
 @doctor1_id, 1, 3, '上门随访，检查患者情况', 1, NOW()),

(@plan2_id, @record2_id, DATE_ADD(NOW(), INTERVAL 12 DAY), 3,
 @doctor2_id, 1, 3, '上门随访，检查患者情况', 1, NOW())

ON DUPLICATE KEY UPDATE `create_time`=NOW();

-- ============================================
-- 五、插入健康数据（30条，涵盖不同患者、不同类型）
-- ============================================
INSERT INTO `health_data` (
    `patient_id`, `data_type`, `data_value`, `unit`, `measure_time`,
    `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`
) VALUES
-- 患者1的健康数据（血压）
(@patient1_id, 1, 130.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient1_id, 2, 85.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient1_id, 1, 135.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient1_id, 2, 88.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient1_id, 1, 128.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 10 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient1_id, 2, 82.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 10 DAY), '晨起', 1, 1, '舒张压正常', NOW()),

-- 患者2的健康数据（血糖）
(@patient2_id, 3, 6.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 2 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient2_id, 4, 7.50, 'mmol/L', DATE_SUB(NOW(), INTERVAL 2 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient2_id, 3, 6.80, 'mmol/L', DATE_SUB(NOW(), INTERVAL 8 DAY), '空腹', 2, 2, '空腹血糖略高', NOW()),
(@patient2_id, 4, 8.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 8 DAY), '餐后2小时', 2, 2, '餐后血糖偏高', NOW()),
(@patient2_id, 3, 5.90, 'mmol/L', DATE_SUB(NOW(), INTERVAL 15 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient2_id, 4, 7.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 15 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),

-- 患者3的健康数据（血压）
(@patient3_id, 1, 145.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 2, 2, '收缩压偏高', NOW()),
(@patient3_id, 2, 95.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 2, 2, '舒张压偏高', NOW()),
(@patient3_id, 1, 142.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 2, 2, '收缩压偏高', NOW()),
(@patient3_id, 2, 92.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 2, 2, '舒张压偏高', NOW()),
(@patient3_id, 1, 148.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 12 DAY), '晨起', 2, 2, '收缩压偏高', NOW()),
(@patient3_id, 2, 96.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 12 DAY), '晨起', 2, 2, '舒张压偏高', NOW()),

-- 患者4的健康数据（血糖）
(@patient4_id, 3, 9.50, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '空腹', 2, 3, '空腹血糖明显偏高', NOW()),
(@patient4_id, 4, 11.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '餐后2小时', 2, 3, '餐后血糖明显偏高', NOW()),
(@patient4_id, 3, 8.80, 'mmol/L', DATE_SUB(NOW(), INTERVAL 6 DAY), '空腹', 2, 3, '空腹血糖偏高', NOW()),
(@patient4_id, 4, 10.50, 'mmol/L', DATE_SUB(NOW(), INTERVAL 6 DAY), '餐后2小时', 2, 3, '餐后血糖偏高', NOW()),
(@patient4_id, 3, 9.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 11 DAY), '空腹', 2, 3, '空腹血糖偏高', NOW()),
(@patient4_id, 4, 10.80, 'mmol/L', DATE_SUB(NOW(), INTERVAL 11 DAY), '餐后2小时', 2, 3, '餐后血糖偏高', NOW()),

-- 患者5的健康数据（血压）
(@patient5_id, 1, 150.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 2, 3, '收缩压明显偏高', NOW()),
(@patient5_id, 2, 100.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 2, 3, '舒张压明显偏高', NOW()),
(@patient5_id, 1, 148.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 9 DAY), '晨起', 2, 3, '收缩压偏高', NOW()),
(@patient5_id, 2, 98.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 9 DAY), '晨起', 2, 3, '舒张压偏高', NOW()),
(@patient5_id, 1, 152.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 16 DAY), '晨起', 2, 3, '收缩压明显偏高', NOW()),
(@patient5_id, 2, 102.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 16 DAY), '晨起', 2, 3, '舒张压明显偏高', NOW())

ON DUPLICATE KEY UPDATE `create_time`=NOW();

-- ============================================
-- 六、插入健康指标数据（关联到随访记录）
-- ============================================
-- 获取随访记录ID
SET @record1_follow1_id = (SELECT id FROM follow_up_record WHERE patient_record_id = @record1_id ORDER BY follow_up_date DESC LIMIT 1);
SET @record2_follow1_id = (SELECT id FROM follow_up_record WHERE patient_record_id = @record2_id ORDER BY follow_up_date DESC LIMIT 1);
SET @record3_follow1_id = (SELECT id FROM follow_up_record WHERE patient_record_id = @record3_id ORDER BY follow_up_date DESC LIMIT 1);
SET @record4_follow1_id = (SELECT id FROM follow_up_record WHERE patient_record_id = @record4_id ORDER BY follow_up_date DESC LIMIT 1);
SET @record5_follow1_id = (SELECT id FROM follow_up_record WHERE patient_record_id = @record5_id ORDER BY follow_up_date DESC LIMIT 1);

INSERT INTO `health_indicator` (
    `follow_up_record_id`, `record_date`, `indicator_type`, `indicator_name`,
    `indicator_value`, `unit`, `is_normal`, `reference_range`, `measure_time`, `remark`, `create_time`
) VALUES
-- 患者1的健康指标
(@record1_follow1_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 1, '收缩压',
 130.00, 'mmHg', 1, '90-140', '晨起', '血压正常', NOW()),
(@record1_follow1_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 1, '舒张压',
 85.00, 'mmHg', 1, '60-90', '晨起', '血压正常', NOW()),
(@record1_follow1_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 5, '心率',
 72.00, '次/分', 1, '60-100', '晨起', '心率正常', NOW()),

-- 患者2的健康指标
(@record2_follow1_id, DATE_SUB(NOW(), INTERVAL 25 DAY), 2, '空腹血糖',
 6.20, 'mmol/L', 1, '3.9-6.1', '空腹', '血糖正常', NOW()),
(@record2_follow1_id, DATE_SUB(NOW(), INTERVAL 25 DAY), 1, '收缩压',
 125.00, 'mmHg', 1, '90-140', '晨起', '血压正常', NOW()),
(@record2_follow1_id, DATE_SUB(NOW(), INTERVAL 25 DAY), 1, '舒张压',
 80.00, 'mmHg', 1, '60-90', '晨起', '血压正常', NOW()),

-- 患者3的健康指标
(@record3_follow1_id, DATE_SUB(NOW(), INTERVAL 40 DAY), 1, '收缩压',
 145.00, 'mmHg', 2, '90-140', '晨起', '血压偏高', NOW()),
(@record3_follow1_id, DATE_SUB(NOW(), INTERVAL 40 DAY), 1, '舒张压',
 95.00, 'mmHg', 2, '60-90', '晨起', '血压偏高', NOW()),
(@record3_follow1_id, DATE_SUB(NOW(), INTERVAL 40 DAY), 5, '心率',
 78.00, '次/分', 1, '60-100', '晨起', '心率正常', NOW()),

-- 患者4的健康指标
(@record4_follow1_id, DATE_SUB(NOW(), INTERVAL 15 DAY), 2, '空腹血糖',
 9.50, 'mmol/L', 2, '3.9-6.1', '空腹', '血糖明显偏高', NOW()),
(@record4_follow1_id, DATE_SUB(NOW(), INTERVAL 15 DAY), 1, '收缩压',
 135.00, 'mmHg', 1, '90-140', '晨起', '血压正常', NOW()),
(@record4_follow1_id, DATE_SUB(NOW(), INTERVAL 15 DAY), 1, '舒张压',
 88.00, 'mmHg', 1, '60-90', '晨起', '血压正常', NOW()),

-- 患者5的健康指标
(@record5_follow1_id, DATE_SUB(NOW(), INTERVAL 20 DAY), 1, '收缩压',
 150.00, 'mmHg', 2, '90-140', '晨起', '血压明显偏高', NOW()),
(@record5_follow1_id, DATE_SUB(NOW(), INTERVAL 20 DAY), 1, '舒张压',
 100.00, 'mmHg', 2, '60-90', '晨起', '血压明显偏高', NOW()),
(@record5_follow1_id, DATE_SUB(NOW(), INTERVAL 20 DAY), 5, '心率',
 82.00, '次/分', 1, '60-100', '晨起', '心率正常', NOW())

ON DUPLICATE KEY UPDATE `create_time`=NOW();

-- ============================================
-- 七、插入健康风险评估数据（5条）
-- ============================================
INSERT INTO `health_risk_assessment` (
    `patient_id`, `patient_record_id`, `assessment_date`, `assessment_type`,
    `overall_risk_level`, `risk_score`, `blood_pressure_risk`, `blood_sugar_risk`,
    `weight_risk`, `medication_compliance_risk`, `main_risk_factors`,
    `assessment_result`, `recommendations`, `doctor_id`, `report_generated`, `create_time`
) VALUES
-- 患者1的评估（低风险）
(@patient1_id, @record1_id, DATE_SUB(NOW(), INTERVAL 5 DAY), 1,
 1, 25.50, 1, NULL, 1, 1, '无明显风险因素',
 '健康风险评估结果：低风险（风险评分：25.50分）',
 '【良好状态】当前风险较低，继续保持良好的生活习惯和用药依从性。\n主要关注：无明显风险因素',
 @doctor1_id, 1, NOW()),

-- 患者2的评估（中风险）
(@patient2_id, @record2_id, DATE_SUB(NOW(), INTERVAL 3 DAY), 1,
 2, 45.00, 1, 2, 1, 1, '血糖异常',
 '健康风险评估结果：中风险（风险评分：45.00分）',
 '【一般建议】存在中等风险，建议加强监测，注意生活方式调整。\n主要关注：血糖异常',
 @doctor2_id, 1, NOW()),

-- 患者3的评估（中风险）
(@patient3_id, @record3_id, DATE_SUB(NOW(), INTERVAL 7 DAY), 1,
 2, 50.00, 2, NULL, 1, 1, '血压异常',
 '健康风险评估结果：中风险（风险评分：50.00分）',
 '【一般建议】存在中等风险，建议加强监测，注意生活方式调整。\n主要关注：血压异常',
 @doctor1_id, 1, NOW()),

-- 患者4的评估（高风险）
(@patient4_id, @record4_id, DATE_SUB(NOW(), INTERVAL 2 DAY), 1,
 3, 75.00, 1, 3, 1, 1, '血糖异常',
 '健康风险评估结果：高风险（风险评分：75.00分）',
 '【重要建议】风险等级较高，建议尽快安排随访，调整治疗方案。\n主要关注：血糖异常',
 @doctor2_id, 1, NOW()),

-- 患者5的评估（高风险）
(@patient5_id, @record5_id, DATE_SUB(NOW(), INTERVAL 4 DAY), 1,
 3, 80.00, 3, NULL, 1, 1, '血压异常',
 '健康风险评估结果：高风险（风险评分：80.00分）',
 '【重要建议】风险等级较高，建议尽快安排随访，调整治疗方案。\n主要关注：血压异常',
 @doctor1_id, 1, NOW())

ON DUPLICATE KEY UPDATE `create_time`=NOW();

-- 八、插入用药提醒模板（模块按钮后端维护）
-- 先更新已有的 3 条模板（避免旧数据过于笼统）
UPDATE `medication_reminder_template`
SET `medication_name` = '氨氯地平片',
    `dosage` = '5mg，每日一次（晨起）',
    `cron_expression` = '0 0 8 * * ?',
    `disease_type_id` = @disease1_id,
    `risk_level` = 3,
    `repeat_interval_minutes` = 30,
    `max_repeat_count` = 3,
    `sort_order` = 1,
    `status` = 1,
    `update_time` = NOW()
WHERE `template_name` = '高血压晨起用药';

UPDATE `medication_reminder_template`
SET `medication_name` = '二甲双胍片',
    `dosage` = '0.5g，每日三次（餐前）',
    `cron_expression` = '0 0 8,12,18 * * ?',
    `disease_type_id` = @disease2_id,
    `risk_level` = 2,
    `repeat_interval_minutes` = 20,
    `max_repeat_count` = 3,
    `sort_order` = 4,
    `status` = 1,
    `update_time` = NOW()
WHERE `template_name` = '糖尿病餐前提醒';

UPDATE `medication_reminder_template`
SET `medication_name` = '阿仑膦酸钠片',
    `dosage` = '70mg，每周一次（周一空腹/晨起，服后需保持直立）',
    `cron_expression` = '0 0 9 ? * MON',
    `disease_type_id` = NULL,
    `risk_level` = NULL,
    `repeat_interval_minutes` = 60,
    `max_repeat_count` = 2,
    `sort_order` = 9,
    `status` = 1,
    `update_time` = NOW()
WHERE `template_name` = '周一复查后提醒';

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '高血压晨起用药', '氨氯地平片', '5mg，每日一次（晨起）', '0 0 8 * * ?',
       @disease1_id, 3, 30, 3, 1, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '高血压晨起用药'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '糖尿病餐前提醒', '二甲双胍片', '0.5g，每日三次（餐前）', '0 0 8,12,18 * * ?',
       @disease2_id, 2, 20, 3, 4, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '糖尿病餐前提醒'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '周一复查后提醒', '阿仑膦酸钠片', '70mg，每周一次（周一空腹/晨起，服后需保持直立）', '0 0 9 ? * MON',
       NULL, NULL, 60, 2, 9, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '周一复查后提醒'
);

-- 八、（补齐）插入更多用药提醒模板（真实用药场景：至少 9 条）
INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '高血压晚间服药（厄贝沙坦）', '厄贝沙坦片', '150mg，每晚一次（晚餐后/睡前）', '0 0 20 * * ?',
       @disease1_id, 2, 30, 3, 2, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '高血压晚间服药（厄贝沙坦）'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '高血压早晚同服（比索洛尔）', '比索洛尔片', '5mg，每日两次（早/晚）', '0 0 8,20 * * ?',
       @disease1_id, 2, 30, 3, 3, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '高血压早晚同服（比索洛尔）'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '糖尿病睡前提醒（甘精胰岛素）', '甘精胰岛素注射液', '10U，睡前一次（22点）', '0 0 22 * * ?',
       @disease2_id, 3, 30, 3, 5, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '糖尿病睡前提醒（甘精胰岛素）'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '心脑血管晨间抗血小板（阿司匹林）', '阿司匹林肠溶片', '100mg，每日一次（早餐后）', '0 0 9 * * ?',
       @disease3_id, 2, 30, 3, 6, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '心脑血管晨间抗血小板（阿司匹林）'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '慢性肾病随餐磷结合剂（碳酸司维拉姆）', '碳酸司维拉姆片', '800mg，每日三次（随餐/餐中）', '0 0 8,12,18 * * ?',
       @disease4_id, 2, 20, 3, 7, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '慢性肾病随餐磷结合剂（碳酸司维拉姆）'
);

INSERT INTO `medication_reminder_template` (
    `template_name`, `medication_name`, `dosage`, `cron_expression`,
    `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
    `sort_order`, `status`, `create_time`, `update_time`
)
SELECT 'COPD早晚吸入用药提醒（布地奈德/福莫特罗）', '布地奈德/福莫特罗吸入剂', '160/4.5mcg，每日两次（早/晚吸入）', '0 0 8,20 * * ?',
       @disease5_id, 3, 20, 4, 8, 1, NOW(), NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = 'COPD早晚吸入用药提醒（布地奈德/福莫特罗）'
);

-- 九、插入用药提醒规则（至少 9 条；用于调度生成实例）
-- 先更新同名规则（避免旧规则过于笼统）
UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor1_id,
    `cron_expression` = '0 0 8 * * ?',
    `medication_name` = '氨氯地平片',
    `dosage` = '5mg，每日一次（晨起）',
    `disease_type_id` = @disease1_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 3,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 30,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '高血压晨起用药规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor2_id,
    `cron_expression` = '0 0 20 * * ?',
    `medication_name` = '厄贝沙坦片',
    `dosage` = '150mg，每晚一次（晚餐后/睡前）',
    `disease_type_id` = @disease1_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 2,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 30,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '高血压晚间服药（厄贝沙坦）规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor1_id,
    `cron_expression` = '0 0 8,20 * * ?',
    `medication_name` = '比索洛尔片',
    `dosage` = '5mg，每日两次（早/晚）',
    `disease_type_id` = @disease1_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 2,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 30,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '高血压早晚同服（比索洛尔）规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor2_id,
    `cron_expression` = '0 0 8,12,18 * * ?',
    `medication_name` = '二甲双胍片',
    `dosage` = '0.5g，每日三次（餐前）',
    `disease_type_id` = @disease2_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 2,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 20,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '糖尿病餐前提醒规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor1_id,
    `cron_expression` = '0 0 22 * * ?',
    `medication_name` = '甘精胰岛素注射液',
    `dosage` = '10U，睡前一次（22点）',
    `disease_type_id` = @disease2_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 3,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 30,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '糖尿病睡前提醒（甘精胰岛素）规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor2_id,
    `cron_expression` = '0 0 9 * * ?',
    `medication_name` = '阿司匹林肠溶片',
    `dosage` = '100mg，每日一次（早餐后）',
    `disease_type_id` = @disease3_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 2,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 30,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '心脑血管晨间抗血小板（阿司匹林）规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor1_id,
    `cron_expression` = '0 0 8,12,18 * * ?',
    `medication_name` = '碳酸司维拉姆片',
    `dosage` = '800mg，每日三次（随餐/餐中）',
    `disease_type_id` = @disease4_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 2,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 20,
    `max_repeat_count` = 3,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '慢性肾病随餐磷结合剂（碳酸司维拉姆）规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor2_id,
    `cron_expression` = '0 0 8,20 * * ?',
    `medication_name` = '布地奈德/福莫特罗吸入剂',
    `dosage` = '160/4.5mcg，每日两次（早/晚吸入）',
    `disease_type_id` = @disease5_id,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = 3,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 20,
    `max_repeat_count` = 4,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = 'COPD早晚吸入用药提醒（布地奈德/福莫特罗）规则';

UPDATE `medication_reminder_rule`
SET `doctor_id` = @doctor1_id,
    `cron_expression` = '0 0 9 ? * MON',
    `medication_name` = '阿仑膦酸钠片',
    `dosage` = '70mg，每周一次（周一空腹/晨起，服后需保持直立）',
    `disease_type_id` = NULL,
    `min_age` = NULL,
    `max_age` = NULL,
    `risk_level` = NULL,
    `patient_group_id` = NULL,
    `repeat_interval_minutes` = 60,
    `max_repeat_count` = 2,
    `status` = 1,
    `start_date` = CURDATE(),
    `end_date` = NULL,
    `next_fire_time` = NULL,
    `update_time` = NOW()
WHERE `rule_name` = '周一复查后提醒规则';

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor1_id, '高血压晨起用药规则', '0 0 8 * * ?',
       '氨氯地平片', '5mg，每日一次（晨起）', @disease1_id,
       NULL, NULL, 3, NULL,
       30, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '高血压晨起用药规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor2_id, '高血压晚间服药（厄贝沙坦）规则', '0 0 20 * * ?',
       '厄贝沙坦片', '150mg，每晚一次（晚餐后/睡前）', @disease1_id,
       NULL, NULL, 2, NULL,
       30, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '高血压晚间服药（厄贝沙坦）规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor1_id, '高血压早晚同服（比索洛尔）规则', '0 0 8,20 * * ?',
       '比索洛尔片', '5mg，每日两次（早/晚）', @disease1_id,
       NULL, NULL, 2, NULL,
       30, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '高血压早晚同服（比索洛尔）规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor2_id, '糖尿病餐前提醒规则', '0 0 8,12,18 * * ?',
       '二甲双胍片', '0.5g，每日三次（餐前）', @disease2_id,
       NULL, NULL, 2, NULL,
       20, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '糖尿病餐前提醒规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor1_id, '糖尿病睡前提醒（甘精胰岛素）规则', '0 0 22 * * ?',
       '甘精胰岛素注射液', '10U，睡前一次（22点）', @disease2_id,
       NULL, NULL, 3, NULL,
       30, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '糖尿病睡前提醒（甘精胰岛素）规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor2_id, '心脑血管晨间抗血小板（阿司匹林）规则', '0 0 9 * * ?',
       '阿司匹林肠溶片', '100mg，每日一次（早餐后）', @disease3_id,
       NULL, NULL, 2, NULL,
       30, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '心脑血管晨间抗血小板（阿司匹林）规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor1_id, '慢性肾病随餐磷结合剂（碳酸司维拉姆）规则', '0 0 8,12,18 * * ?',
       '碳酸司维拉姆片', '800mg，每日三次（随餐/餐中）', @disease4_id,
       NULL, NULL, 2, NULL,
       20, 3,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '慢性肾病随餐磷结合剂（碳酸司维拉姆）规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor2_id, 'COPD早晚吸入用药提醒（布地奈德/福莫特罗）规则', '0 0 8,20 * * ?',
       '布地奈德/福莫特罗吸入剂', '160/4.5mcg，每日两次（早/晚吸入）', @disease5_id,
       NULL, NULL, 3, NULL,
       20, 4,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = 'COPD早晚吸入用药提醒（布地奈德/福莫特罗）规则'
);

INSERT INTO `medication_reminder_rule` (
  `doctor_id`, `rule_name`, `cron_expression`,
  `medication_name`, `dosage`, `disease_type_id`,
  `min_age`, `max_age`, `risk_level`, `patient_group_id`,
  `repeat_interval_minutes`, `max_repeat_count`,
  `status`, `start_date`, `end_date`, `next_fire_time`,
  `create_time`, `update_time`
)
SELECT @doctor1_id, '周一复查后提醒规则', '0 0 9 ? * MON',
       '阿仑膦酸钠片', '70mg，每周一次（周一空腹/晨起，服后需保持直立）', NULL,
       NULL, NULL, NULL, NULL,
       60, 2,
       1, CURDATE(), NULL, NULL,
       NOW(), NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM `medication_reminder_rule` WHERE `rule_name` = '周一复查后提醒规则'
);

-- 十、插入健康知识数据已移除（健康知识模块已删除）

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 十、脚本执行完成
-- ============================================
-- 补充数据统计：
--   - 随访记录：10条
--   - 随访计划：8条
--   - 随访任务：12条
--   - 健康数据：30条
--   - 健康指标：15条
--   - 健康风险评估：5条
--   - 健康知识：15条
-- ============================================



-- ========== 原 04_seed_patient_health.sql ==========

-- ============================================
-- 居家康复和远程随访管理平台 - 患者端功能补充数据
-- ============================================
-- 说明：
-- 1. 本脚本用于补充患者端功能测试数据
-- 2. 包含：健康数据录入、用药提醒、健康知识浏览等
-- 3. 执行前请确保已执行 database/schema.sql 与本文件前半部分（或直接 database/init.sql）
-- 4. 本脚本使用 ON DUPLICATE KEY UPDATE，可安全重复执行
-- ============================================

USE `slow_disease`;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 一、获取基础数据ID（动态获取）
-- ============================================
SET @patient1_id = (SELECT id FROM patient WHERE patient_no = 'P2024001' LIMIT 1);
SET @patient2_id = (SELECT id FROM patient WHERE patient_no = 'P2024002' LIMIT 1);
SET @patient3_id = (SELECT id FROM patient WHERE patient_no = 'P2024003' LIMIT 1);
SET @patient4_id = (SELECT id FROM patient WHERE patient_no = 'P2024004' LIMIT 1);
SET @patient5_id = (SELECT id FROM patient WHERE patient_no = 'P2024005' LIMIT 1);

SET @record1_id = (SELECT id FROM patient_record WHERE patient_id = @patient1_id LIMIT 1);
SET @record2_id = (SELECT id FROM patient_record WHERE patient_id = @patient2_id LIMIT 1);
SET @record3_id = (SELECT id FROM patient_record WHERE patient_id = @patient3_id LIMIT 1);
SET @record4_id = (SELECT id FROM patient_record WHERE patient_id = @patient4_id LIMIT 1);
SET @record5_id = (SELECT id FROM patient_record WHERE patient_id = @patient5_id LIMIT 1);

-- ============================================
-- 二、插入健康数据（患者自主录入的数据）
-- ============================================
-- 数据类型：1-血压（收缩压），2-血压（舒张压），3-血糖（空腹），4-血糖（餐后），5-体重，6-心率

-- 患者1的健康数据（高血压患者，最近30天的血压数据）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
-- 最近7天的血压数据
(@patient1_id, 1, 135.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 2, 2, '晨起测量', NOW()),
(@patient1_id, 2, 88.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 1, 132.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 2, 85.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 1, 138.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 2, 2, '晨起测量', NOW()),
(@patient1_id, 2, 90.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 1, 130.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 4 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 2, 82.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 4 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 1, 140.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 2, 2, '晨起测量', NOW()),
(@patient1_id, 2, 92.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 2, 2, '晨起测量', NOW()),
(@patient1_id, 1, 128.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 6 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 2, 80.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 6 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 1, 133.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 2, 86.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 1, 1, '晨起测量', NOW()),
-- 体重数据
(@patient1_id, 5, 72.50, 'kg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 5, 72.30, 'kg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient1_id, 5, 72.80, 'kg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 1, 1, '晨起测量', NOW()),
-- 心率数据
(@patient1_id, 6, 72.00, '次/分', DATE_SUB(NOW(), INTERVAL 1 DAY), '静息', 1, 1, '静息测量', NOW()),
(@patient1_id, 6, 75.00, '次/分', DATE_SUB(NOW(), INTERVAL 3 DAY), '静息', 1, 1, '静息测量', NOW()),
(@patient1_id, 6, 70.00, '次/分', DATE_SUB(NOW(), INTERVAL 5 DAY), '静息', 1, 1, '静息测量', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者2的健康数据（糖尿病患者，血糖数据）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
-- 最近7天的血糖数据（空腹和餐后）
(@patient2_id, 3, 6.2, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '空腹', 1, 1, '空腹测量', NOW()),
(@patient2_id, 4, 8.5, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '餐后2小时', 1, 1, '餐后2小时', NOW()),
(@patient2_id, 3, 6.8, 'mmol/L', DATE_SUB(NOW(), INTERVAL 2 DAY), '空腹', 2, 2, '空腹测量', NOW()),
(@patient2_id, 4, 9.2, 'mmol/L', DATE_SUB(NOW(), INTERVAL 2 DAY), '餐后2小时', 2, 2, '餐后2小时', NOW()),
(@patient2_id, 3, 5.9, 'mmol/L', DATE_SUB(NOW(), INTERVAL 3 DAY), '空腹', 1, 1, '空腹测量', NOW()),
(@patient2_id, 4, 8.0, 'mmol/L', DATE_SUB(NOW(), INTERVAL 3 DAY), '餐后2小时', 1, 1, '餐后2小时', NOW()),
(@patient2_id, 3, 7.1, 'mmol/L', DATE_SUB(NOW(), INTERVAL 4 DAY), '空腹', 2, 2, '空腹测量', NOW()),
(@patient2_id, 4, 9.8, 'mmol/L', DATE_SUB(NOW(), INTERVAL 4 DAY), '餐后2小时', 2, 2, '餐后2小时', NOW()),
(@patient2_id, 3, 6.0, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '空腹', 1, 1, '空腹测量', NOW()),
(@patient2_id, 4, 7.8, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '餐后2小时', 1, 1, '餐后2小时', NOW()),
(@patient2_id, 3, 6.5, 'mmol/L', DATE_SUB(NOW(), INTERVAL 6 DAY), '空腹', 1, 1, '空腹测量', NOW()),
(@patient2_id, 4, 8.3, 'mmol/L', DATE_SUB(NOW(), INTERVAL 6 DAY), '餐后2小时', 1, 1, '餐后2小时', NOW()),
(@patient2_id, 3, 6.3, 'mmol/L', DATE_SUB(NOW(), INTERVAL 7 DAY), '空腹', 1, 1, '空腹测量', NOW()),
(@patient2_id, 4, 8.6, 'mmol/L', DATE_SUB(NOW(), INTERVAL 7 DAY), '餐后2小时', 1, 1, '餐后2小时', NOW()),
-- 体重数据
(@patient2_id, 5, 68.20, 'kg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient2_id, 5, 68.50, 'kg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient2_id, 5, 68.00, 'kg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 1, 1, '晨起测量', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者3的健康数据（高血压患者）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient3_id, 1, 125.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient3_id, 2, 78.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 1 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient3_id, 1, 128.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient3_id, 2, 80.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient3_id, 1, 122.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 1, 1, '晨起测量', NOW()),
(@patient3_id, 2, 75.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 5 DAY), '晨起', 1, 1, '晨起测量', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者4的健康数据（糖尿病患者）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient4_id, 3, 7.5, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '空腹', 2, 2, '空腹测量', NOW()),
(@patient4_id, 4, 10.2, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '餐后2小时', 2, 2, '餐后2小时', NOW()),
(@patient4_id, 3, 7.8, 'mmol/L', DATE_SUB(NOW(), INTERVAL 3 DAY), '空腹', 2, 2, '空腹测量', NOW()),
(@patient4_id, 4, 10.5, 'mmol/L', DATE_SUB(NOW(), INTERVAL 3 DAY), '餐后2小时', 2, 2, '餐后2小时', NOW()),
(@patient4_id, 3, 7.2, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '空腹', 2, 2, '空腹测量', NOW()),
(@patient4_id, 4, 9.8, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '餐后2小时', 2, 2, '餐后2小时', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者端健康数据补充：让“健康趋势分析”能按指标类型切换展示
-- 目标：对每位测试患者补齐常见 dataType（1/2/3/4/5/6），并在最近30天内增加足够多的采样点

-- 患者1补充：血糖（dataType=3/4）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient1_id, 3, 6.30, 'mmol/L', DATE_SUB(NOW(), INTERVAL 2 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient1_id, 3, 6.60, 'mmol/L', DATE_SUB(NOW(), INTERVAL 6 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient1_id, 3, 6.10, 'mmol/L', DATE_SUB(NOW(), INTERVAL 10 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient1_id, 3, 6.40, 'mmol/L', DATE_SUB(NOW(), INTERVAL 14 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient1_id, 4, 7.80, 'mmol/L', DATE_SUB(NOW(), INTERVAL 2 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient1_id, 4, 8.10, 'mmol/L', DATE_SUB(NOW(), INTERVAL 6 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient1_id, 4, 7.60, 'mmol/L', DATE_SUB(NOW(), INTERVAL 10 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient1_id, 4, 7.90, 'mmol/L', DATE_SUB(NOW(), INTERVAL 14 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者2补充：血压 + 心率（dataType=1/2/6）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient2_id, 1, 124.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient2_id, 1, 128.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 6 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient2_id, 1, 122.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 10 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient2_id, 1, 126.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 14 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient2_id, 2, 78.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient2_id, 2, 80.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 6 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient2_id, 2, 76.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 10 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient2_id, 2, 79.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 14 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient2_id, 6, 71.00, '次/分', DATE_SUB(NOW(), INTERVAL 3 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient2_id, 6, 73.00, '次/分', DATE_SUB(NOW(), INTERVAL 7 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient2_id, 6, 70.00, '次/分', DATE_SUB(NOW(), INTERVAL 11 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient2_id, 6, 74.00, '次/分', DATE_SUB(NOW(), INTERVAL 15 DAY), '静息', 1, 1, '心率正常', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者3补充：血糖 + 血压已存在，补充体重/心率（dataType=3/4/5/6）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient3_id, 3, 6.90, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '空腹', 2, 2, '空腹血糖略高', NOW()),
(@patient3_id, 3, 6.60, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient3_id, 3, 6.40, 'mmol/L', DATE_SUB(NOW(), INTERVAL 9 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient3_id, 3, 6.70, 'mmol/L', DATE_SUB(NOW(), INTERVAL 13 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient3_id, 4, 8.60, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '餐后2小时', 2, 2, '餐后血糖偏高', NOW()),
(@patient3_id, 4, 8.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '餐后2小时', 2, 2, '餐后血糖偏高', NOW()),
(@patient3_id, 4, 7.90, 'mmol/L', DATE_SUB(NOW(), INTERVAL 9 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient3_id, 4, 8.30, 'mmol/L', DATE_SUB(NOW(), INTERVAL 13 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient3_id, 5, 68.40, 'kg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient3_id, 5, 68.10, 'kg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient3_id, 5, 68.60, 'kg', DATE_SUB(NOW(), INTERVAL 11 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient3_id, 5, 68.30, 'kg', DATE_SUB(NOW(), INTERVAL 15 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient3_id, 6, 72.00, '次/分', DATE_SUB(NOW(), INTERVAL 3 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient3_id, 6, 75.00, '次/分', DATE_SUB(NOW(), INTERVAL 7 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient3_id, 6, 70.00, '次/分', DATE_SUB(NOW(), INTERVAL 11 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient3_id, 6, 74.00, '次/分', DATE_SUB(NOW(), INTERVAL 15 DAY), '静息', 1, 1, '心率正常', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者4补充：血压 + 体重/心率（dataType=1/2/5/6）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient4_id, 1, 136.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient4_id, 1, 140.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 6 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient4_id, 1, 132.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 10 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient4_id, 1, 138.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 14 DAY), '晨起', 1, 1, '收缩压正常', NOW()),
(@patient4_id, 2, 86.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 2 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient4_id, 2, 88.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 6 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient4_id, 2, 84.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 10 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient4_id, 2, 87.00, 'mmHg', DATE_SUB(NOW(), INTERVAL 14 DAY), '晨起', 1, 1, '舒张压正常', NOW()),
(@patient4_id, 5, 71.20, 'kg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient4_id, 5, 71.00, 'kg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient4_id, 5, 71.40, 'kg', DATE_SUB(NOW(), INTERVAL 11 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient4_id, 5, 71.10, 'kg', DATE_SUB(NOW(), INTERVAL 15 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient4_id, 6, 70.00, '次/分', DATE_SUB(NOW(), INTERVAL 3 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient4_id, 6, 72.00, '次/分', DATE_SUB(NOW(), INTERVAL 7 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient4_id, 6, 74.00, '次/分', DATE_SUB(NOW(), INTERVAL 11 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient4_id, 6, 71.00, '次/分', DATE_SUB(NOW(), INTERVAL 15 DAY), '静息', 1, 1, '心率正常', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- 患者5补充：血糖 + 体重/心率（dataType=3/4/5/6）
INSERT INTO `health_data` (`patient_id`, `data_type`, `data_value`, `unit`, `measure_time`, `measure_scene`, `is_normal`, `risk_level`, `remark`, `create_time`)
VALUES
(@patient5_id, 3, 6.40, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient5_id, 3, 6.80, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '空腹', 2, 2, '空腹血糖略高', NOW()),
(@patient5_id, 3, 6.60, 'mmol/L', DATE_SUB(NOW(), INTERVAL 9 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient5_id, 3, 6.50, 'mmol/L', DATE_SUB(NOW(), INTERVAL 13 DAY), '空腹', 1, 1, '空腹血糖正常', NOW()),
(@patient5_id, 4, 7.90, 'mmol/L', DATE_SUB(NOW(), INTERVAL 1 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient5_id, 4, 8.60, 'mmol/L', DATE_SUB(NOW(), INTERVAL 5 DAY), '餐后2小时', 2, 2, '餐后血糖偏高', NOW()),
(@patient5_id, 4, 8.20, 'mmol/L', DATE_SUB(NOW(), INTERVAL 9 DAY), '餐后2小时', 2, 2, '餐后血糖偏高', NOW()),
(@patient5_id, 4, 8.10, 'mmol/L', DATE_SUB(NOW(), INTERVAL 13 DAY), '餐后2小时', 1, 1, '餐后血糖正常', NOW()),
(@patient5_id, 5, 73.10, 'kg', DATE_SUB(NOW(), INTERVAL 3 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient5_id, 5, 73.00, 'kg', DATE_SUB(NOW(), INTERVAL 7 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient5_id, 5, 73.40, 'kg', DATE_SUB(NOW(), INTERVAL 11 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient5_id, 5, 73.20, 'kg', DATE_SUB(NOW(), INTERVAL 15 DAY), '晨起', 1, 1, '体重正常', NOW()),
(@patient5_id, 6, 72.00, '次/分', DATE_SUB(NOW(), INTERVAL 3 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient5_id, 6, 74.00, '次/分', DATE_SUB(NOW(), INTERVAL 7 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient5_id, 6, 70.00, '次/分', DATE_SUB(NOW(), INTERVAL 11 DAY), '静息', 1, 1, '心率正常', NOW()),
(@patient5_id, 6, 73.00, '次/分', DATE_SUB(NOW(), INTERVAL 15 DAY), '静息', 1, 1, '心率正常', NOW())
ON DUPLICATE KEY UPDATE `data_value`=`data_value`;

-- ============================================
-- 三、插入用药提醒数据（已移除）
-- ============================================
-- （用药提醒改为“医护端规则+调度实例”模式，本地初始化脚本不再插入旧版 reminders 数据）

-- ============================================
-- 五、脚本执行完成
-- ============================================
-- 患者端测试数据已补充完成
-- 患者可以：
-- 1. 查看自己的健康数据录入历史
-- 2. 查看健康趋势分析
-- 3. 管理用药提醒
-- 4. （健康知识模块已移除）
-- ============================================

SET FOREIGN_KEY_CHECKS = 1;


-- ========== — 开始 05 扩容（可选删除整块） — ==========

-- ============================================
-- 医护端数据扩容脚本（目标：核心业务数据提升到 40~50+ 量级）
-- 说明：
-- 1) 本脚本仅补充“医护端”主要业务表数据：follow_up_plan / follow_up_record / follow_up_task / health_indicator
-- 2) 采用“先清理扩容样本，再插入”的方式，支持重复执行
-- 3) 不改动原始基础测试数据（仅处理 remark/plan_name 带“扩容”前缀的数据）
-- ============================================

USE `slow_disease`;

SET FOREIGN_KEY_CHECKS = 0;

-- 基础 ID（若某些编号不存在，使用 IFNULL 回退）
SET @doctor1_id = (SELECT id FROM doctor WHERE doctor_no = 'D001' LIMIT 1);
SET @doctor2_id = (SELECT id FROM doctor WHERE doctor_no = 'D002' LIMIT 1);

SET @record1_id = (SELECT pr.id FROM patient_record pr JOIN patient p ON p.id = pr.patient_id WHERE p.patient_no = 'P2024001' LIMIT 1);
SET @record2_id = (SELECT pr.id FROM patient_record pr JOIN patient p ON p.id = pr.patient_id WHERE p.patient_no = 'P2024002' LIMIT 1);
SET @record3_id = (SELECT pr.id FROM patient_record pr JOIN patient p ON p.id = pr.patient_id WHERE p.patient_no = 'P2024003' LIMIT 1);
SET @record4_id = (SELECT pr.id FROM patient_record pr JOIN patient p ON p.id = pr.patient_id WHERE p.patient_no = 'P2024004' LIMIT 1);
SET @record5_id = (SELECT pr.id FROM patient_record pr JOIN patient p ON p.id = pr.patient_id WHERE p.patient_no = 'P2024005' LIMIT 1);

SET @fallback_record_id = (SELECT id FROM patient_record ORDER BY id LIMIT 1);
SET @fallback_doctor_id = (SELECT id FROM doctor ORDER BY id LIMIT 1);

SET @record1_id = IFNULL(@record1_id, @fallback_record_id);
SET @record2_id = IFNULL(@record2_id, @fallback_record_id);
SET @record3_id = IFNULL(@record3_id, @fallback_record_id);
SET @record4_id = IFNULL(@record4_id, @fallback_record_id);
SET @record5_id = IFNULL(@record5_id, @fallback_record_id);
SET @doctor1_id = IFNULL(@doctor1_id, @fallback_doctor_id);
SET @doctor2_id = IFNULL(@doctor2_id, @fallback_doctor_id);

-- --------------------------------------------
-- 一、清理上次扩容样本（幂等）
-- --------------------------------------------
DELETE FROM `health_indicator` WHERE `remark` LIKE '扩容指标样本-%';
DELETE FROM `follow_up_task` WHERE `description` LIKE '扩容任务样本-%';
DELETE FROM `follow_up_record` WHERE `remark` LIKE '扩容随访样本-%';
DELETE FROM `follow_up_plan` WHERE `plan_name` LIKE '扩容计划-%';

-- 构造 1..40 的序列表（兼容性更好，避免 WITH 语法在部分 MySQL 环境差异）
DROP TEMPORARY TABLE IF EXISTS `tmp_seq`;
CREATE TEMPORARY TABLE `tmp_seq` (
  `n` INT NOT NULL PRIMARY KEY
);
INSERT INTO `tmp_seq` (`n`) VALUES
(1),(2),(3),(4),(5),(6),(7),(8),(9),(10),
(11),(12),(13),(14),(15),(16),(17),(18),(19),(20),
(21),(22),(23),(24),(25),(26),(27),(28),(29),(30),
(31),(32),(33),(34),(35),(36),(37),(38),(39),(40);

-- --------------------------------------------
-- 二、扩容随访计划（40条）
-- --------------------------------------------
INSERT INTO `follow_up_plan` (
    `patient_record_id`, `plan_name`, `plan_type`, `start_date`, `end_date`,
    `frequency`, `next_follow_up_date`, `doctor_id`, `plan_status`,
    `auto_generate_task`, `description`, `create_time`, `update_time`
)
SELECT
    CASE MOD(s.n, 5)
        WHEN 1 THEN @record1_id
        WHEN 2 THEN @record2_id
        WHEN 3 THEN @record3_id
        WHEN 4 THEN @record4_id
        ELSE @record5_id
    END AS patient_record_id,
    CONCAT('扩容计划-', LPAD(s.n, 2, '0')) AS plan_name,
    CASE MOD(s.n, 3)
        WHEN 1 THEN 1
        WHEN 2 THEN 2
        ELSE 3
    END AS plan_type,
    DATE_SUB(CURDATE(), INTERVAL (20 + MOD(s.n, 12)) DAY) AS start_date,
    DATE_ADD(CURDATE(), INTERVAL (30 + MOD(s.n, 20)) DAY) AS end_date,
    CASE MOD(s.n, 4)
        WHEN 0 THEN 7
        WHEN 1 THEN 14
        WHEN 2 THEN 21
        ELSE 30
    END AS frequency,
    DATE_ADD(CURDATE(), INTERVAL (1 + MOD(s.n, 15)) DAY) AS next_follow_up_date,
    CASE MOD(s.n, 2)
        WHEN 0 THEN @doctor1_id
        ELSE @doctor2_id
    END AS doctor_id,
    CASE
        WHEN s.n <= 28 THEN 1
        WHEN s.n <= 35 THEN 2
        ELSE 3
    END AS plan_status,
    1 AS auto_generate_task,
    CONCAT('扩容计划样本，序号=', s.n, '，用于医护端分页与筛选压力验证') AS description,
    NOW(),
    NOW()
FROM `tmp_seq` s;

-- --------------------------------------------
-- 三、扩容随访记录（40条）
-- --------------------------------------------
INSERT INTO `follow_up_record` (
    `patient_record_id`, `follow_up_date`, `follow_up_method`, `doctor_id`,
    `chief_complaint`, `present_illness`, `physical_examination`, `auxiliary_examination`,
    `diagnosis`, `treatment_plan`, `medical_advice`, `lifestyle_guidance`,
    `next_follow_up_date`, `follow_up_result`, `remark`, `create_time`, `update_time`
)
SELECT
    CASE MOD(s.n, 5)
        WHEN 1 THEN @record1_id
        WHEN 2 THEN @record2_id
        WHEN 3 THEN @record3_id
        WHEN 4 THEN @record4_id
        ELSE @record5_id
    END AS patient_record_id,
    DATE_SUB(CURDATE(), INTERVAL MOD(s.n, 30) DAY) AS follow_up_date,
    CASE MOD(s.n, 4)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        ELSE 4
    END AS follow_up_method,
    CASE MOD(s.n, 2)
        WHEN 0 THEN @doctor1_id
        ELSE @doctor2_id
    END AS doctor_id,
    CONCAT('扩容随访主诉-', s.n),
    CONCAT('扩容现病史-', s.n),
    CONCAT('血压：', 118 + MOD(s.n, 28), '/', 72 + MOD(s.n, 18), ' mmHg；心率：', 68 + MOD(s.n, 15), ' 次/分'),
    CONCAT('扩容辅助检查-', s.n),
    CASE MOD(s.n, 3)
        WHEN 0 THEN '高血压随访'
        WHEN 1 THEN '糖尿病随访'
        ELSE '慢病综合随访'
    END AS diagnosis,
    '继续现有用药，按计划复诊',
    '坚持规律作息与饮食管理',
    '每周至少中等强度运动 3 次',
    DATE_ADD(CURDATE(), INTERVAL (7 + MOD(s.n, 20)) DAY) AS next_follow_up_date,
    CASE MOD(s.n, 4)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        ELSE 4
    END AS follow_up_result,
    CONCAT('扩容随访样本-', LPAD(s.n, 2, '0')) AS remark,
    NOW(),
    NOW()
FROM `tmp_seq` s;

-- --------------------------------------------
-- 四、扩容随访任务（每个扩容计划生成1条，共40条）
-- --------------------------------------------
INSERT INTO `follow_up_task` (
    `follow_up_plan_id`, `patient_record_id`, `task_date`, `task_type`, `doctor_id`,
    `task_status`, `priority`, `description`, `apply_status`, `create_time`
)
SELECT
    p.id AS follow_up_plan_id,
    p.patient_record_id,
    DATE_ADD(CURDATE(), INTERVAL (1 + MOD(p.id, 20)) DAY) AS task_date,
    CASE p.plan_type
        WHEN 3 THEN 3
        ELSE 1
    END AS task_type,
    p.doctor_id,
    CASE MOD(p.id, 5)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        WHEN 2 THEN 3
        WHEN 3 THEN 5
        ELSE 4
    END AS task_status,
    CASE MOD(p.id, 3)
        WHEN 0 THEN 1
        WHEN 1 THEN 2
        ELSE 3
    END AS priority,
    CONCAT('扩容任务样本-', p.plan_name),
    4 AS apply_status,
    NOW()
FROM `follow_up_plan` p
WHERE p.plan_name LIKE '扩容计划-%';

-- --------------------------------------------
-- 五、扩容健康指标（每条扩容随访记录插入2条，共80条）
-- --------------------------------------------
INSERT INTO `health_indicator` (
    `follow_up_record_id`, `record_date`, `indicator_type`, `indicator_name`,
    `indicator_value`, `unit`, `is_normal`, `reference_range`, `measure_time`, `remark`, `create_time`
)
SELECT
    r.id,
    r.follow_up_date,
    1 AS indicator_type,
    '收缩压' AS indicator_name,
    CAST(118 + MOD(r.id, 28) AS DECIMAL(10,2)) AS indicator_value,
    'mmHg',
    CASE
        WHEN (118 + MOD(r.id, 28)) > 140 THEN 2
        WHEN (118 + MOD(r.id, 28)) < 90 THEN 3
        ELSE 1
    END AS is_normal,
    '90-140',
    '晨起',
    CONCAT('扩容指标样本-', r.id, '-SBP'),
    NOW()
FROM `follow_up_record` r
WHERE r.remark LIKE '扩容随访样本-%'

UNION ALL

SELECT
    r.id,
    r.follow_up_date,
    1 AS indicator_type,
    '舒张压' AS indicator_name,
    CAST(72 + MOD(r.id, 18) AS DECIMAL(10,2)) AS indicator_value,
    'mmHg',
    CASE
        WHEN (72 + MOD(r.id, 18)) > 90 THEN 2
        WHEN (72 + MOD(r.id, 18)) < 60 THEN 3
        ELSE 1
    END AS is_normal,
    '60-90',
    '晨起',
    CONCAT('扩容指标样本-', r.id, '-DBP'),
    NOW()
FROM `follow_up_record` r
WHERE r.remark LIKE '扩容随访样本-%';

DROP TEMPORARY TABLE IF EXISTS `tmp_seq`;

SET FOREIGN_KEY_CHECKS = 1;

-- 结果参考（执行后大致规模）：
-- follow_up_plan: 原始8 + 扩容40 ≈ 48
-- follow_up_record: 原始10 + 扩容40 ≈ 50
-- follow_up_task: 原始12 + 扩容40 ≈ 52
-- health_indicator: 原始15 + 扩容80 ≈ 95

-- ========== — 结束 05 扩容 — ==========


-- ========== 原 06_patch_patient_login.sql ==========

-- ============================================
-- 居家康复和远程随访管理平台 - 补充患者登录账号
-- ============================================
-- 适用场景：库中已有 patient 数据，但 sys_user 中缺少 user_type=3 的患者账号，导致患者端无法登录。
-- 可重复执行：仅对尚未存在同名 username 的患者插入。
--
-- 规则（与后端 AuthService 一致）：
--   username = patient.patient_no
--   password = MD5(身份证号后 6 位) 小写十六进制
--
USE `slow_disease`;

INSERT INTO `sys_user` (`username`, `password`, `real_name`, `user_type`, `patient_id`, `phone`, `status`, `create_time`)
SELECT p.`patient_no`, LOWER(MD5(RIGHT(TRIM(p.`id_card`), 6))), p.`name`, 3, p.`id`, p.`phone`, 1, NOW()
FROM `patient` p
WHERE p.`status` = 1
  AND NOT EXISTS (SELECT 1 FROM `sys_user` u WHERE u.`username` = p.`patient_no`);


-- ========== 原 07_maintenance.sql ==========

-- ============================================
-- 维护脚本（合并）：表 COMMENT、RBAC/空表种子、演示数据口径刷新
-- 幂等，可重复执行（亦可通过单独 SOURCE database/seed.sql 仅刷新本段之后内容，视环境而定）
-- ============================================

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------------
-- 一、表级中文备注（Navicat「注释」列；与业务模块一致）
-- ---------------------------------------------------------------------------

ALTER TABLE `disease_type` COMMENT = '疾病类型字典表';
ALTER TABLE `doctor` COMMENT = '医生信息表';
ALTER TABLE `follow_up_plan` COMMENT = '随访计划表';
ALTER TABLE `follow_up_record` COMMENT = '随访记录表';
ALTER TABLE `follow_up_task` COMMENT = '随访任务表（计划生成、患者确认与执行）';
ALTER TABLE `health_data` COMMENT = '患者健康数据表（血压、血糖等自测数据）';
ALTER TABLE `health_indicator` COMMENT = '随访健康指标表（随访时记录的检验/检查指标）';
ALTER TABLE `health_risk_assessment` COMMENT = '健康风险评估表';
ALTER TABLE `medication_record` COMMENT = '随访用药记录表（关联随访记录的用药方案）';
ALTER TABLE `medication_reminder_instance` COMMENT = '用药提醒实例表（规则触发的单次提醒执行记录）';
ALTER TABLE `medication_reminder_rule` COMMENT = '用药提醒规则表（Cron 与重复策略）';
ALTER TABLE `medication_reminder_template` COMMENT = '用药提醒模板表（医护可套用的标准提醒方案）';
ALTER TABLE `patient` COMMENT = '患者基本信息表';
ALTER TABLE `patient_group` COMMENT = '患者分组表（慢病管理、科研随访等）';
ALTER TABLE `patient_group_member` COMMENT = '患者分组成员表';
ALTER TABLE `patient_record` COMMENT = '患者档案表（患者与疾病维度的诊疗档案）';

-- 系统表（若已带注释，重复执行仍为幂等）
ALTER TABLE `sys_config` COMMENT = '系统参数配置表';
ALTER TABLE `sys_dict` COMMENT = '数据字典表';
ALTER TABLE `sys_permission` COMMENT = '系统权限表';
ALTER TABLE `sys_role` COMMENT = '系统角色表';
ALTER TABLE `sys_role_permission` COMMENT = '角色权限关联表';
ALTER TABLE `sys_user` COMMENT = '系统用户表';
ALTER TABLE `sys_user_role` COMMENT = '用户角色关联表';

-- ---------------------------------------------------------------------------
-- 二、空表 / 无数据表：补充演示数据（仅在尚无数据时插入）
-- ---------------------------------------------------------------------------

-- 2.1 权限定义（RBAC，按 permission_code 逐条补齐）
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'workbench:view', '工作台', 1, '/dashboard', NULL, 1, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'workbench:view');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'patient:list', '患者与档案', 1, '/patient', NULL, 2, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'patient:list');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'follow:manage', '随访管理', 1, '/follow-up', NULL, 3, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'follow:manage');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'health:data', '健康数据', 1, '/health', NULL, 4, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'health:data');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'risk:assessment', '风险评估', 1, '/risk', NULL, 5, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'risk:assessment');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'medication:remind', '用药提醒', 1, '/medication', NULL, 6, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'medication:remind');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'group:manage', '患者分组', 1, '/group', NULL, 7, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'group:manage');
INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `permission_path`, `parent_id`, `sort_order`, `status`, `create_time`, `update_time`)
SELECT 'system:manage', '系统管理', 1, '/system', NULL, 8, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'system:manage');

-- 2.2 角色-权限：管理员全部；医生除系统管理；患者端侧重首页与健康/风险/用药
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `create_time`)
SELECT r.`id`, p.`id`, NOW()
FROM `sys_role` r
CROSS JOIN `sys_permission` p
WHERE r.`role_code` = 'admin'
  AND NOT EXISTS (
    SELECT 1 FROM `sys_role_permission` x WHERE x.`role_id` = r.`id` AND x.`permission_id` = p.`id`
  );

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `create_time`)
SELECT r.`id`, p.`id`, NOW()
FROM `sys_role` r
CROSS JOIN `sys_permission` p
WHERE r.`role_code` = 'doctor'
  AND p.`permission_code` <> 'system:manage'
  AND NOT EXISTS (
    SELECT 1 FROM `sys_role_permission` x WHERE x.`role_id` = r.`id` AND x.`permission_id` = p.`id`
  );

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `create_time`)
SELECT r.`id`, p.`id`, NOW()
FROM `sys_role` r
CROSS JOIN `sys_permission` p
WHERE r.`role_code` = 'patient'
  AND p.`permission_code` IN ('workbench:view', 'health:data', 'risk:assessment', 'medication:remind')
  AND NOT EXISTS (
    SELECT 1 FROM `sys_role_permission` x WHERE x.`role_id` = r.`id` AND x.`permission_id` = p.`id`
  );

-- 2.3 用户-角色（按 user_type 绑定）
INSERT INTO `sys_user_role` (`user_id`, `role_id`, `create_time`)
SELECT u.`id`, r.`id`, NOW()
FROM `sys_user` u
JOIN `sys_role` r ON (
  (u.`user_type` = 1 AND r.`role_code` = 'admin')
  OR (u.`user_type` = 2 AND r.`role_code` = 'doctor')
  OR (u.`user_type` = 3 AND r.`role_code` = 'patient')
)
WHERE NOT EXISTS (
  SELECT 1 FROM `sys_user_role` x WHERE x.`user_id` = u.`id` AND x.`role_id` = r.`id`
);

-- 2.4 随访用药记录（挂接前 3 条随访记录，仅当表为空时）
INSERT INTO `medication_record` (
  `follow_up_record_id`, `medication_name`, `specification`, `dosage`, `frequency`,
  `start_date`, `end_date`, `is_long_term`, `medication_status`, `compliance`,
  `create_time`, `update_time`
)
SELECT `id`, '苯磺酸氨氯地平片', '5mg*28片', '口服，每日1次，每次1片', '每日1次',
  DATE_SUB(CURDATE(), INTERVAL 90 DAY), NULL, 1, 1, 1, NOW(), NOW()
FROM `follow_up_record`
WHERE NOT EXISTS (SELECT 1 FROM `medication_record` LIMIT 1)
ORDER BY `id` LIMIT 1;

INSERT INTO `medication_record` (
  `follow_up_record_id`, `medication_name`, `specification`, `dosage`, `frequency`,
  `start_date`, `end_date`, `is_long_term`, `medication_status`, `compliance`,
  `create_time`, `update_time`
)
SELECT `id`, '二甲双胍片', '0.5g*48片', '口服，每日3次，每次1片', '每日3次',
  DATE_SUB(CURDATE(), INTERVAL 120 DAY), NULL, 1, 1, 1, NOW(), NOW()
FROM `follow_up_record`
WHERE NOT EXISTS (SELECT 1 FROM `medication_record` WHERE `medication_name` = '二甲双胍片')
ORDER BY `id` LIMIT 1 OFFSET 1;

INSERT INTO `medication_record` (
  `follow_up_record_id`, `medication_name`, `specification`, `dosage`, `frequency`,
  `start_date`, `end_date`, `is_long_term`, `medication_status`, `compliance`,
  `create_time`, `update_time`
)
SELECT `id`, '阿司匹林肠溶片', '100mg*30片', '口服，每日1次，每次1片', '每日1次',
  DATE_SUB(CURDATE(), INTERVAL 60 DAY), NULL, 1, 1, 2, NOW(), NOW()
FROM `follow_up_record`
WHERE NOT EXISTS (SELECT 1 FROM `medication_record` WHERE `medication_name` = '阿司匹林肠溶片')
ORDER BY `id` LIMIT 1 OFFSET 2;

-- 2.5 患者分组 + 成员
INSERT INTO `patient_group` (
  `group_name`, `description`, `group_type`, `doctor_id`, `color`, `patient_count`, `status`, `create_time`, `update_time`
)
SELECT
  '高血压重点管理组',
  '本院慢病管理—高血压随访患者分组（演示数据）',
  4,
  (SELECT `id` FROM `doctor` WHERE `doctor_no` = 'D001' LIMIT 1),
  '#409EFF',
  0,
  1,
  NOW(),
  NOW()
WHERE NOT EXISTS (SELECT 1 FROM `patient_group` LIMIT 1);

INSERT INTO `patient_group_member` (`group_id`, `patient_id`, `join_time`, `remark`)
SELECT g.`id`, p.`id`, NOW(), '演示入组'
FROM `patient_group` g
JOIN `patient` p ON p.`patient_no` IN ('P2024001', 'P2024003')
WHERE g.`group_name` = '高血压重点管理组'
  AND NOT EXISTS (
    SELECT 1 FROM `patient_group_member` m
    WHERE m.`group_id` = g.`id` AND m.`patient_id` = p.`id`
  );

UPDATE `patient_group` g
SET `patient_count` = (
  SELECT COUNT(*) FROM `patient_group_member` m WHERE m.`group_id` = g.`id`
),
`update_time` = NOW()
WHERE g.`group_name` = '高血压重点管理组';

-- 2.6 用药提醒模板（与「管理端功能补充数据」一致场景，缺则补）
SET @disease_ht := (SELECT `id` FROM `disease_type` WHERE `disease_code` = 'HT001' LIMIT 1);
SET @disease_dm := (SELECT `id` FROM `disease_type` WHERE `disease_code` = 'DM001' LIMIT 1);

INSERT INTO `medication_reminder_template` (
  `template_name`, `medication_name`, `dosage`, `cron_expression`,
  `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
  `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '高血压晨起用药', '氨氯地平片', '5mg，每日一次（晨起）', '0 0 8 * * ?',
       @disease_ht, 3, 30, 3, 1, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '高血压晨起用药');

INSERT INTO `medication_reminder_template` (
  `template_name`, `medication_name`, `dosage`, `cron_expression`,
  `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
  `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '糖尿病餐前提醒', '二甲双胍片', '0.5g，每日三次（餐前）', '0 0 8,12,18 * * ?',
       @disease_dm, 2, 20, 3, 4, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '糖尿病餐前提醒');

INSERT INTO `medication_reminder_template` (
  `template_name`, `medication_name`, `dosage`, `cron_expression`,
  `disease_type_id`, `risk_level`, `repeat_interval_minutes`, `max_repeat_count`,
  `sort_order`, `status`, `create_time`, `update_time`
)
SELECT '高血压晚间服药（厄贝沙坦）', '厄贝沙坦片', '150mg，每晚一次（晚餐后/睡前）', '0 0 20 * * ?',
       @disease_ht, 2, 30, 3, 2, 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `medication_reminder_template` WHERE `template_name` = '高血压晚间服药（厄贝沙坦）');

-- ##########################################################################
-- 以下为：演示数据口径刷新（同文件第二部分）
-- ##########################################################################

-- ============================================
-- 居家康复与远程随访管理平台
-- 演示数据刷新 v3：对齐当前实体/表设计，替换旧版「占位」文案，
-- 使用偏真实的慢病场景、体征数值与虚构中文姓名（非真实公民信息）
-- ============================================
-- 执行前：建议备份数据库。可重复执行（以 patient_no / doctor_no 等为锚更新）。
-- 患者登录：密码仍为「身份证号后 6 位」明文经 MD5 后与 sys_user.password 比对（与 AuthService 一致）。
-- ============================================

USE `slow_disease`;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------------
-- 1. 医生（与 sys_user doctor1/doctor2 展示名一致）
-- ---------------------------------------------------------------------------
UPDATE `doctor` SET
  `name` = '王建国',
  `title` = '主任医师',
  `department` = '心血管内科',
  `phone` = '010-65321001',
  `email` = 'wang.jianguo@demo-hospital.cn',
  `specialty` = '冠心病、原发性高血压、慢性心力衰竭的慢病管理与远程随访',
  `create_time` = IFNULL(`create_time`, NOW())
WHERE `doctor_no` = 'D001';

UPDATE `doctor` SET
  `name` = '刘晓敏',
  `title` = '副主任医师',
  `department` = '内分泌代谢科',
  `phone` = '010-65321002',
  `email` = 'liu.xiaomin@demo-hospital.cn',
  `specialty` = '2型糖尿病、肥胖与代谢综合征、甲状腺疾病合并血糖异常',
  `create_time` = IFNULL(`create_time`, NOW())
WHERE `doctor_no` = 'D002';

UPDATE `sys_user` u
JOIN `doctor` d ON d.`doctor_no` = 'D001' AND u.`username` = 'doctor1'
SET u.`real_name` = d.`name`, u.`phone` = d.`phone`, u.`email` = d.`email`, u.`update_time` = NOW();

UPDATE `sys_user` u
JOIN `doctor` d ON d.`doctor_no` = 'D002' AND u.`username` = 'doctor2'
SET u.`real_name` = d.`name`, u.`phone` = d.`phone`, u.`email` = d.`email`, u.`update_time` = NOW();

UPDATE `sys_user`
SET `real_name` = '科室主任', `update_time` = NOW()
WHERE `username` = 'admin' AND `user_type` = 1;

UPDATE `sys_role`
SET `role_name` = '科室主任',
    `description` = '科室主任（主任医生端），负责医生管理与全院数据统计',
    `update_time` = NOW()
WHERE `role_code` = 'admin';

-- ---------------------------------------------------------------------------
-- 2. 患者主数据（虚构身份证号仅用于演示，请勿用于实名业务）
-- ---------------------------------------------------------------------------
UPDATE `patient` SET
  `name` = '陈志远',
  `gender` = 1,
  `birth_date` = '1975-05-15',
  `age` = TIMESTAMPDIFF(YEAR, '1975-05-15', CURDATE()),
  `id_card` = '110101197505152412',
  `phone` = '13901001001',
  `emergency_contact` = '吴玉梅',
  `emergency_phone` = '13901001101',
  `address` = '北京市朝阳区望京街道阜荣街某小区 3 号楼 2 单元',
  `occupation` = '软件工程师',
  `insurance_type` = '城镇职工基本医疗保险',
  `insurance_no` = 'YB1101012024HT0001',
  `remark` = '合并超重（BMI 约 27），久坐少动。',
  `update_time` = NOW()
WHERE `patient_no` = 'P2024001';

UPDATE `patient` SET
  `name` = '林婉清',
  `gender` = 2,
  `birth_date` = '1968-08-20',
  `age` = TIMESTAMPDIFF(YEAR, '1968-08-20', CURDATE()),
  `id_card` = '110101196808203628',
  `phone` = '13901001002',
  `emergency_contact` = '林海峰',
  `emergency_phone` = '13901001102',
  `address` = '北京市海淀区中关村街道知春路某院 5 号',
  `occupation` = '中学教师（已退休）',
  `insurance_type` = '城镇职工基本医疗保险',
  `insurance_no` = 'YB1101012024DM0002',
  `remark` = '糖尿病肾病 CKD G2，饮食控制尚可。',
  `update_time` = NOW()
WHERE `patient_no` = 'P2024002';

UPDATE `patient` SET
  `name` = '周文博',
  `gender` = 1,
  `birth_date` = '1955-12-10',
  `age` = TIMESTAMPDIFF(YEAR, '1955-12-10', CURDATE()),
  `id_card` = '110101195512103517',
  `phone` = '13901001003',
  `emergency_contact` = '周晓兰',
  `emergency_phone` = '13901001103',
  `address` = '北京市西城区月坛街道南礼士路某胡同',
  `occupation` = '退休干部',
  `insurance_type` = '城乡居民基本医疗保险',
  `insurance_no` = 'YB1101012024HT0003',
  `remark` = '新发高血压半年，合并颈动脉粥样硬化斑块。',
  `update_time` = NOW()
WHERE `patient_no` = 'P2024003';

UPDATE `patient` SET
  `name` = '赵雪梅',
  `gender` = 2,
  `birth_date` = '1972-03-25',
  `age` = TIMESTAMPDIFF(YEAR, '1972-03-25', CURDATE()),
  `id_card` = '110101197203254729',
  `phone` = '13901001004',
  `emergency_contact` = '赵建军',
  `emergency_phone` = '13901001104',
  `address` = '北京市东城区东直门街道海运仓小区',
  `occupation` = '财务会计',
  `insurance_type` = '城镇职工基本医疗保险',
  `insurance_no` = 'YB1101012024DM0004',
  `remark` = '2 型糖尿病 8 年，近期 HbA1c 偏高，需强化生活方式干预。',
  `update_time` = NOW()
WHERE `patient_no` = 'P2024004';

UPDATE `patient` SET
  `name` = '孙国栋',
  `gender` = 1,
  `birth_date` = '1980-07-08',
  `age` = TIMESTAMPDIFF(YEAR, '1980-07-08', CURDATE()),
  `id_card` = '110101198007085836',
  `phone` = '13901001005',
  `emergency_contact` = '孙丽华',
  `emergency_phone` = '13901001105',
  `address` = '北京市丰台区方庄街道芳古园一区',
  `occupation` = '市场营销',
  `insurance_type` = '城镇职工基本医疗保险',
  `insurance_no` = 'YB1101012024HT0005',
  `remark` = '高血压 3 级高危，父亲早发冠心病家族史。',
  `update_time` = NOW()
WHERE `patient_no` = 'P2024005';

-- 同步患者端账号展示名与密码哈希（身份证后 6 位 → MD5）
UPDATE `sys_user` u
JOIN `patient` p ON p.`patient_no` = u.`username`
SET u.`real_name` = p.`name`,
    u.`phone` = p.`phone`,
    u.`password` = LOWER(MD5(RIGHT(TRIM(p.`id_card`), 6))),
    u.`update_time` = NOW()
WHERE u.`user_type` = 3;

-- ---------------------------------------------------------------------------
-- 3. 疾病类型说明（更贴近临床随访用语）
-- ---------------------------------------------------------------------------
UPDATE `disease_type` SET `description` = '原发性高血压及高血压合并危险因素人群，需血压监测、靶器官评估与用药依从性管理。' WHERE `disease_code` = 'HT001';
UPDATE `disease_type` SET `description` = '以胰岛素抵抗为主的 2 型糖尿病，强调血糖、血压、血脂综合管理及低血糖预防。' WHERE `disease_code` = 'DM001';
UPDATE `disease_type` SET `description` = '稳定型心绞痛 / 血运重建术后等冠心病人群，需抗血小板、降脂达标与症状监测。' WHERE `disease_code` = 'CHD001';
UPDATE `disease_type` SET `description` = '慢性肾脏病（CKD）分期管理，关注 eGFR、蛋白尿及用药肾毒性。' WHERE `disease_code` = 'CKD001';
UPDATE `disease_type` SET `description` = '慢阻肺（COPD）长期氧疗与吸入药物规范使用，急性加重预防。' WHERE `disease_code` = 'COPD001';

-- ---------------------------------------------------------------------------
-- 4. 患者档案（病情描述与随访参数）
-- ---------------------------------------------------------------------------
UPDATE `patient_record` pr
JOIN `patient` p ON p.`id` = pr.`patient_id` AND p.`patient_no` = 'P2024001'
SET pr.`condition_description` = '原发性高血压（2 级），合并超重。门诊已启动 ARB 单药治疗，目标诊室血压＜130/80mmHg。',
    pr.`initial_symptoms` = '偶发后枕部胀闷，测血压波动于 140–150/90–95mmHg。',
    pr.`family_history` = '父亲 60 岁诊断高血压，母亲体健。',
    pr.`allergy_history` = '否认药物及食物过敏史。',
    pr.`remark` = '建议完善颈动脉超声与同型半胱氨酸。',
    pr.`update_time` = NOW();

UPDATE `patient_record` pr
JOIN `patient` p ON p.`id` = pr.`patient_id` AND p.`patient_no` = 'P2024002'
SET pr.`condition_description` = '2 型糖尿病 10 年，合并糖尿病肾病 CKD G2、视网膜病变背景期。',
    pr.`initial_symptoms` = '多饮多尿不明显，近期体检发现空腹血糖 8.4mmol/L。',
    pr.`family_history` = '母亲及一姐患 2 型糖尿病。',
    pr.`allergy_history` = '青霉素皮试阳性（既往）。',
    pr.`remark` = '注意 eGFR 变化下二甲双胍与 SGLT2i 使用指征。',
    pr.`update_time` = NOW();

UPDATE `patient_record` pr
JOIN `patient` p ON p.`id` = pr.`patient_id` AND p.`patient_no` = 'P2024003'
SET pr.`condition_description` = '高血压（1–2 级），颈动脉粥样硬化斑块（稳定型），血脂边缘升高。',
    pr.`initial_symptoms` = '头晕、乏力间断 2 月，自测血压最高 158/96mmHg。',
    pr.`family_history` = '否认早发心血管病家族史。',
    pr.`allergy_history` = '否认。',
    pr.`remark` = '强化他汀治疗目标 LDL-C＜1.8mmol/L。',
    pr.`update_time` = NOW();

UPDATE `patient_record` pr
JOIN `patient` p ON p.`id` = pr.`patient_id` AND p.`patient_no` = 'P2024004'
SET pr.`condition_description` = '2 型糖尿病，合并肥胖（BMI 30）、脂肪肝；近期 HbA1c 8.1%。',
    pr.`initial_symptoms` = '乏力、视物模糊，随机血糖 14mmol/L。',
    pr.`family_history` = '父母均有糖尿病。',
    pr.`allergy_history` = '否认。',
    pr.`remark` = '建议营养科会诊，评估 GLP-1RA 适应证。',
    pr.`update_time` = NOW();

UPDATE `patient_record` pr
JOIN `patient` p ON p.`id` = pr.`patient_id` AND p.`patient_no` = 'P2024005'
SET pr.`condition_description` = '高血压 3 级（高危），合并左室肥厚（超声提示），吸烟史已戒 1 年。',
    pr.`initial_symptoms` = '活动后胸闷、气促，血压最高 168/108mmHg。',
    pr.`family_history` = '父亲 55 岁急性心肌梗死。',
    pr.`allergy_history` = '否认。',
    pr.`remark` = '已加用 β 受体阻滞剂，注意心率与气道情况。',
    pr.`update_time` = NOW();

-- ---------------------------------------------------------------------------
-- 5. 随访记录：按患者轮换主诉/查体模板（保留原 id 与日期逻辑）
-- ---------------------------------------------------------------------------
UPDATE `follow_up_record` f
JOIN `patient_record` pr ON f.`patient_record_id` = pr.`id`
JOIN `patient` p ON pr.`patient_id` = p.`id` AND p.`patient_no` = 'P2024001'
SET f.`chief_complaint` = ELT(MOD(f.`id`, 4) + 1,
    '复诊：偶然后枕部胀痛，家庭血压多数 128–138/78–88mmHg。',
    '电话随访：无胸痛、无视物模糊，服药无漏服。',
    '自诉近期加班多，入睡困难，血压偶达 142/92mmHg。',
    '规律快走锻炼，体重较上次下降约 1.5kg，头晕症状减轻。'),
    f.`present_illness` = ELT(MOD(f.`id`, 4) + 1,
    '原发性高血压随访中，目前厄贝沙坦 150mg qd，否认水肿。',
    '依从性良好，家庭监测早晚各 1 次，记录完整。',
    '睡眠 5–6 小时/日，咖啡因摄入较多。',
    '饮食控盐尚可，自测腰围缩小 2cm。'),
    f.`physical_examination` = ELT(MOD(f.`id`, 4) + 1,
    'BP 136/84mmHg，HR 68bpm，心肺腹（-），下肢无浮肿。',
    '电话随访未查体，嘱继续监测并记录。',
    '门诊 BP 144/90mmHg，HR 76bpm，余未见明显阳性体征。',
    'BP 130/80mmHg，HR 64bpm，颈静脉无怒张。'),
    f.`auxiliary_examination` = ELT(MOD(f.`id`, 4) + 1,
    '近期生化：Cr、eGFR 正常，尿微量白蛋白/肌酐比 25mg/g。',
    '未复查实验室，择期补做血脂四项。',
    '心电图：窦性心律，左室高电压趋势。',
    '心脏彩超：左室壁厚度上限，EF 60%。'),
    f.`diagnosis` = ELT(MOD(f.`id`, 4) + 1,
    '原发性高血压（2 级，高危）',
    '原发性高血压（药物控制可）',
    '原发性高血压（血压波动，与睡眠相关）',
    '原发性高血压（生活方式改善后趋于达标）'),
    f.`treatment_plan` = ELT(MOD(f.`id`, 4) + 1,
    '维持 ARB，必要时联合长效 CCB；4 周内复诊看家庭血压趋势。',
    '继续当前方案，建议睡眠卫生指导。',
    '暂上调 ARB 或加用 CCB 由门诊评估；限制咖啡因。',
    '维持现方案，鼓励有氧与抗阻运动结合。'),
    f.`medical_advice` = '目标血压＜130/80mmHg；限盐＜5g/d；戒烟酒；不适随诊。',
    f.`lifestyle_guidance` = '推荐 DASH 饮食原则；每周中等强度运动≥150 分钟；体重每月复测。',
    f.`remark` = '慢病管理门诊远程随访归档',
    f.`update_time` = NOW();

UPDATE `follow_up_record` f
JOIN `patient_record` pr ON f.`patient_record_id` = pr.`id`
JOIN `patient` p ON pr.`patient_id` = p.`id` AND p.`patient_no` = 'P2024002'
SET f.`chief_complaint` = ELT(MOD(f.`id`, 4) + 1,
    '血糖控制尚可，偶餐后 2h 血糖偏高。',
    '无低血糖发作，无手足麻木加重。',
    '近期足部皮肤干燥，无破溃。',
    '复查 HbA1c 6.7%，较前下降。'),
    f.`present_illness` = ELT(MOD(f.`id`, 4) + 1,
    '2 型糖尿病，二甲双胍+DPP-4i 联合，饮食控制一般。',
    '空腹血糖 6.0–6.8mmol/L，餐后波动 8–11mmol/L。',
    '否认发热、尿频尿痛。',
    '体重稳定，夜间无多尿。'),
    f.`physical_examination` = ELT(MOD(f.`id`, 4) + 1,
    'BP 128/78mmHg，BMI 24.5，足背动脉搏动对称，10g 尼龙丝感觉可。',
    '电话随访，嘱自查足部。',
    '门诊 BP 130/82mmHg，甲状腺不大。',
    '体重 62kg，腰围 78cm。'),
    f.`auxiliary_examination` = ELT(MOD(f.`id`, 4) + 1,
    'HbA1c 6.5%，空腹 C 肽偏低，LDL-C 2.4mmol/L。',
    '尿 ACR 轻度升高，eGFR 稳定。',
    '眼底照相：背景期改变，较前稳定。',
    '肝酶正常，腹部超声示脂肪肝轻度。'),
    f.`diagnosis` = '2 型糖尿病（伴慢性并发症风险）',
    f.`treatment_plan` = ELT(MOD(f.`id`, 4) + 1,
    '维持降糖方案，强化碳水化合物计数与分餐。',
    '评估是否加用 SGLT2i（肾功能允许）。',
    '足部护理教育，皮肤科保湿建议。',
    '血脂接近目标，继续他汀。'),
    f.`medical_advice` = '自我血糖监测（空腹+三餐后轮换）；预防低血糖；每年并发症筛查。',
    f.`lifestyle_guidance` = '控制精制糖与饱和脂肪；每周 150 分钟有氧；足部每日检查。',
    f.`remark` = '内分泌代谢科慢病随访',
    f.`update_time` = NOW();

UPDATE `follow_up_record` f
JOIN `patient_record` pr ON f.`patient_record_id` = pr.`id`
JOIN `patient` p ON pr.`patient_id` = p.`id` AND p.`patient_no` IN ('P2024003','P2024004','P2024005')
SET f.`remark` = CONCAT('患者 ', p.`name`, ' — ', IF(p.`patient_no` IN ('P2024003','P2024005'), '心血管慢病', '代谢内分泌'), ' 远程随访记录'),
    f.`medical_advice` = IF(p.`patient_no` = 'P2024004',
      '强化血糖与体重管理，眼科、肾病科联合随访。',
      '监测血压/症状变化，规律用药，避免自行停药。'),
    f.`update_time` = NOW()
WHERE p.`patient_no` IN ('P2024003','P2024004','P2024005');

-- ---------------------------------------------------------------------------
-- 6. 随访计划名称与说明（去重模板化描述）
-- ---------------------------------------------------------------------------
UPDATE `follow_up_plan` pl
JOIN `patient_record` pr ON pl.`patient_record_id` = pr.`id`
JOIN `patient` p ON pr.`patient_id` = p.`id`
SET pl.`description` = CONCAT(
    '针对 ', p.`name`, '（', p.`patient_no`, '）的慢病随访：血压/症状、用药依从性与检验复查时点由主管医师个体化调整。'),
    pl.`update_time` = NOW();

-- ---------------------------------------------------------------------------
-- 7. 系统参数：去掉过时厂商硬编码，改为可配置说明
-- ---------------------------------------------------------------------------
UPDATE `sys_config` SET
  `config_value` = 'configurable',
  `config_name` = '大模型提供方标识',
  `description` = '对接外部大模型时在应用层配置；此处仅存占位标识，不绑定具体厂商。',
  `update_time` = NOW()
WHERE `config_key` = 'ai.provider';

UPDATE `sys_config` SET
  `config_value` = 'general-chat',
  `config_name` = '默认对话模型标识',
  `description` = '与具体部署环境一致，在 application.yml / 环境变量中覆盖。',
  `update_time` = NOW()
WHERE `config_key` = 'ai.model';

-- ---------------------------------------------------------------------------
-- 8. 用药记录：通用名 + 规格 + 用法（演示）
-- ---------------------------------------------------------------------------
UPDATE `medication_record` m
JOIN (
  SELECT MIN(m2.`id`) AS `mid`
  FROM `medication_record` m2
  JOIN `follow_up_record` f2 ON m2.`follow_up_record_id` = f2.`id`
  JOIN `patient_record` pr2 ON f2.`patient_record_id` = pr2.`id`
  JOIN `patient` p2 ON pr2.`patient_id` = p2.`id` AND p2.`patient_no` = 'P2024001'
  WHERE m2.`medication_name` LIKE '%氨氯地平%' OR m2.`medication_name` LIKE '%苯磺酸%'
) x ON m.`id` = x.`mid`
SET m.`medication_name` = '厄贝沙坦片',
    m.`specification` = '150mg×7 片/盒',
    m.`dosage` = '口服，150mg，每日一次，晨起空腹或餐后均可',
    m.`frequency` = 'qd',
    m.`remark` = 'ARB 类，注意监测血钾与肌酐。',
    m.`update_time` = NOW();

UPDATE `medication_record` m
JOIN (
  SELECT MIN(m2.`id`) AS `mid`
  FROM `medication_record` m2
  JOIN `follow_up_record` f2 ON m2.`follow_up_record_id` = f2.`id`
  JOIN `patient_record` pr2 ON f2.`patient_record_id` = pr2.`id`
  JOIN `patient` p2 ON pr2.`patient_id` = p2.`id` AND p2.`patient_no` = 'P2024002'
  WHERE m2.`medication_name` LIKE '%二甲双胍%'
) x ON m.`id` = x.`mid`
SET m.`medication_name` = '盐酸二甲双胍缓释片',
    m.`specification` = '0.5g×30 片/瓶',
    m.`dosage` = '口服，0.5g，每日两次，早晚餐餐中服',
    m.`frequency` = 'bid',
    m.`remark` = '注意胃肠道反应，肾功能 eGFR 需达标使用。',
    m.`update_time` = NOW();

UPDATE `medication_record` m
JOIN (
  SELECT MIN(m2.`id`) AS `mid`
  FROM `medication_record` m2
  JOIN `follow_up_record` f2 ON m2.`follow_up_record_id` = f2.`id`
  JOIN `patient_record` pr2 ON f2.`patient_record_id` = pr2.`id`
  JOIN `patient` p2 ON pr2.`patient_id` = p2.`id` AND p2.`patient_no` = 'P2024001'
  WHERE m2.`medication_name` LIKE '%阿司匹林%'
) x ON m.`id` = x.`mid`
SET m.`medication_name` = '阿司匹林肠溶片',
    m.`specification` = '100mg×30 片/盒',
    m.`dosage` = '口服，100mg，每日一次，早餐后',
    m.`frequency` = 'qd',
    m.`remark` = '心脑血管二级预防，注意出血风险与胃肠道症状。',
    m.`update_time` = NOW();

-- ---------------------------------------------------------------------------
-- 9. 健康风险评估：结论与建议书面化
-- ---------------------------------------------------------------------------
UPDATE `health_risk_assessment` h
JOIN `patient` p ON h.`patient_id` = p.`id` AND p.`patient_no` = 'P2024001'
SET h.`overall_risk_level` = 3,
    h.`risk_score` = GREATEST(IFNULL(h.`risk_score`, 0), 62),
    h.`assessment_result` = '总体心血管风险分层：高危。血压控制尚可，需持续生活方式干预与规律随访。',
    h.`main_risk_factors` = '高血压、超重、久坐、年龄与男性性别。',
    h.`recommendations` = '家庭血压日记；减重 3–5%；血脂复查；年度颈动脉超声。';

UPDATE `health_risk_assessment` h
JOIN `patient` p ON h.`patient_id` = p.`id` AND p.`patient_no` = 'P2024002'
SET h.`assessment_result` = '糖尿病慢性并发症风险：中-高危。血糖总体尚可，需关注尿微量白蛋白与眼底。',
    h.`main_risk_factors` = '病程长、糖尿病肾病早期改变、血脂边缘升高。',
    h.`recommendations` = '强化血糖波动管理；足部护理；每年并发症筛查套餐。';

UPDATE `health_risk_assessment` h
JOIN `patient` p ON h.`patient_id` = p.`id` AND p.`patient_no` = 'P2024003'
SET h.`assessment_result` = '动脉粥样硬化性心血管病风险：中危。血压新近升高，合并颈动脉斑块。',
    h.`main_risk_factors` = '高血压、血脂边缘升高、年龄。',
    h.`recommendations` = '他汀治疗与 LDL-C 目标；戒烟；6–12 个月颈动脉超声复查。';

UPDATE `health_risk_assessment` h
JOIN `patient` p ON h.`patient_id` = p.`id` AND p.`patient_no` = 'P2024004'
SET h.`assessment_result` = '代谢综合征与糖尿病并发症风险：高危。血糖控制欠佳，合并肥胖与脂肪肝。',
    h.`main_risk_factors` = '高血糖、肥胖、久坐、家族史。',
    h.`recommendations` = '营养与运动干预；评估 GLP-1RA；眼科与肾病筛查。';

UPDATE `health_risk_assessment` h
JOIN `patient` p ON h.`patient_id` = p.`id` AND p.`patient_no` = 'P2024005'
SET h.`assessment_result` = '心血管事件风险：高危。3 级高血压合并左室肥厚与早发冠心病家族史。',
    h.`main_risk_factors` = '血压显著升高、靶器官损害线索、吸烟史（已戒）。',
    h.`recommendations` = '强化降压与心率管理；心超随访；避免过度劳累，警惕胸痛症状。';

-- ---------------------------------------------------------------------------
-- 10. 健康自测数据备注规范化（不改动数值，仅备注）
-- ---------------------------------------------------------------------------
UPDATE `health_data` d
JOIN `patient` p ON d.`patient_id` = p.`id`
SET d.`remark` = CONCAT(
    p.`name`,
    CASE d.`data_type`
      WHEN 1 THEN '｜家庭收缩压'
      WHEN 2 THEN '｜家庭舒张压'
      WHEN 3 THEN '｜空腹血糖'
      WHEN 4 THEN '｜餐后2h血糖'
      WHEN 5 THEN '｜体重'
      WHEN 6 THEN '｜静息心率'
      ELSE '｜健康数据'
    END,
    IF(d.`measure_scene` IS NULL OR d.`measure_scene` = '', '', CONCAT('（', d.`measure_scene`, '）'))
  ),
  d.`create_time` = d.`create_time`
WHERE d.`id` > 0;

-- ---------------------------------------------------------------------------
-- 11. 健康指标：参考范围与名称统一
-- ---------------------------------------------------------------------------
UPDATE `health_indicator` SET
  `reference_range` = CASE `indicator_type`
    WHEN 1 THEN '90–140 mmHg'
    WHEN 2 THEN '60–90 mmHg'
    WHEN 3 THEN '3.9–6.1 mmol/L（空腹）'
    WHEN 4 THEN '4.4–7.8 mmol/L（餐后2h）'
    ELSE `reference_range`
  END,
  `indicator_name` = CASE `indicator_type`
    WHEN 1 THEN '收缩压'
    WHEN 2 THEN '舒张压'
    WHEN 3 THEN '空腹血糖'
    WHEN 4 THEN '餐后2h血糖'
    WHEN 5 THEN '体重'
    WHEN 6 THEN '心率'
    ELSE `indicator_name`
  END
WHERE `id` > 0;

-- ---------------------------------------------------------------------------
-- 12. 患者分组（若已有演示分组则刷新文案）
-- ---------------------------------------------------------------------------
UPDATE `patient_group` SET
  `group_name` = '原发性高血压重点随访组',
  `description` = '纳入诊室或家庭血压未达标、或合并靶器官损害线索的高血压患者，便于医护批量随访与宣教（演示数据）。',
  `update_time` = NOW()
WHERE `group_name` LIKE '%高血压%' OR `group_name` LIKE '%管理组%';

-- ---------------------------------------------------------------------------
-- 13. 陈志远（P2024001）全链路演示：用药实例（预期/已到点/历史多种结果）+ 康复训练任务
-- 说明：依赖既有规则与随访计划；可重复执行。
-- ---------------------------------------------------------------------------
SET @demo_czh_pid := (SELECT id FROM `patient` WHERE `patient_no` = 'P2024001' LIMIT 1);
SET @demo_czh_rid := (SELECT id FROM `patient_record` WHERE `patient_id` = @demo_czh_pid ORDER BY `id` ASC LIMIT 1);
SET @demo_czh_plan := (SELECT id FROM `follow_up_plan` WHERE `patient_record_id` = @demo_czh_rid AND `plan_name` = '高血压定期随访计划' LIMIT 1);
SET @demo_d1 := (SELECT id FROM `doctor` WHERE `doctor_no` = 'D001' LIMIT 1);

SET @r_aml := (SELECT id FROM `medication_reminder_rule` WHERE `rule_name` = '高血压晨起用药规则' LIMIT 1);
SET @r_eir := (SELECT id FROM `medication_reminder_rule` WHERE `rule_name` = '高血压晚间服药（厄贝沙坦）规则' LIMIT 1);
SET @r_bis := (SELECT id FROM `medication_reminder_rule` WHERE `rule_name` = '高血压早晚同服（比索洛尔）规则' LIMIT 1);
SET @r_asp := (SELECT id FROM `medication_reminder_rule` WHERE `rule_name` = '心脑血管晨间抗血小板（阿司匹林）规则' LIMIT 1);

DELETE FROM `medication_reminder_instance`
WHERE `patient_id` <=> @demo_czh_pid AND `cycle_id` LIKE 'demo-czh-%';

-- 用药实例：用 JOIN 写入，避免会话变量 @r_* 为 NULL 时整段被跳过（客户端分批执行时常见问题）
-- 待处理 ×5：预期 / 已到点 / 逾期 / 明日双药（比索洛尔+氨氯地平，触发多药提示）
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
WHERE p.`id` <=> @demo_czh_pid;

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
WHERE p.`id` <=> @demo_czh_pid;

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
WHERE p.`id` <=> @demo_czh_pid;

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
WHERE p.`id` <=> @demo_czh_pid;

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
WHERE p.`id` <=> @demo_czh_pid;

-- 历史：已确认服用 / 超时（厄贝沙坦）/ 阿司匹林规则若存在则再插一条超时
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
WHERE p.`id` <=> @demo_czh_pid;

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
WHERE p.`id` <=> @demo_czh_pid;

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
WHERE p.`id` <=> @demo_czh_pid;

-- 康复训练：清理旧演示行后写入（task_type=3，与后端一致）
DELETE FROM `follow_up_task`
WHERE `patient_record_id` = @demo_czh_rid AND `description` LIKE '【演示-CZH】%';

INSERT INTO `follow_up_task` (
  `follow_up_plan_id`, `patient_record_id`, `task_date`, `task_type`,
  `doctor_id`, `task_status`, `priority`, `description`,
  `apply_status`, `patient_confirm_status`, `patient_evaluation`,
  `patient_confirm_time`, `create_time`
)
SELECT @demo_czh_plan, @demo_czh_rid, CURDATE(), 3,
       @demo_d1, 1, 2, '【演示-CZH】快走 20–30min + 血压自测打卡',
       4, NULL, NULL, NULL, NOW(6)
FROM DUAL
WHERE @demo_czh_plan IS NOT NULL AND @demo_czh_rid IS NOT NULL AND @demo_d1 IS NOT NULL;

INSERT INTO `follow_up_task` (
  `follow_up_plan_id`, `patient_record_id`, `task_date`, `task_type`,
  `doctor_id`, `task_status`, `priority`, `description`,
  `apply_status`, `patient_confirm_status`, `patient_evaluation`,
  `patient_confirm_time`, `create_time`
)
SELECT @demo_czh_plan, @demo_czh_rid, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 3,
       @demo_d1, 1, 2, '【演示-CZH】上肢抗阻 + 呼吸放松训练',
       4, NULL, NULL, NULL, NOW(6)
FROM DUAL
WHERE @demo_czh_plan IS NOT NULL AND @demo_czh_rid IS NOT NULL AND @demo_d1 IS NOT NULL;

INSERT INTO `follow_up_task` (
  `follow_up_plan_id`, `patient_record_id`, `task_date`, `task_type`,
  `doctor_id`, `task_status`, `priority`, `description`,
  `apply_status`, `patient_confirm_status`, `patient_evaluation`,
  `patient_confirm_time`, `create_time`
)
SELECT @demo_czh_plan, @demo_czh_rid, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 3,
       @demo_d1, 5, 2, '【演示-CZH】有氧踏车（逾期待补照）',
       4, NULL, NULL, NULL, NOW(6)
FROM DUAL
WHERE @demo_czh_plan IS NOT NULL AND @demo_czh_rid IS NOT NULL AND @demo_d1 IS NOT NULL;

INSERT INTO `follow_up_task` (
  `follow_up_plan_id`, `patient_record_id`, `task_date`, `task_type`,
  `doctor_id`, `task_status`, `priority`, `description`,
  `apply_status`, `patient_confirm_status`, `patient_evaluation`,
  `patient_confirm_time`, `create_time`
)
SELECT @demo_czh_plan, @demo_czh_rid, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 3,
       @demo_d1, 3, 2, '【演示-CZH】居家踏阶训练（已完成上传）',
       2, 2, '{"photoUrl":"/images/rehab-training/demo/czh-done.jpg","uploadTime":"2026-04-22T15:27:00"}',
       CAST('2026-04-22 15:27:00' AS DATETIME(6)), NOW(6)
FROM DUAL
WHERE @demo_czh_plan IS NOT NULL AND @demo_czh_rid IS NOT NULL AND @demo_d1 IS NOT NULL;

-- ============================================
-- 完成。登录提示：患者账号为用户名=患者编号，密码=身份证后 6 位（演示证号）。
-- 陈志远：P2024001；执行本节前请已跑过用药规则初始化。康复演示图路径可为占位，上传后会替换为真实 URL。
-- ============================================
