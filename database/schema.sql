-- =============================================================================
-- schema.sql — 数据库结构 + 基础种子（合并自原 01_schema_and_core_seed.sql、02_migrate_v2.sql）
-- 执行顺序：由 init.sql 或 init_core.sql 引用；勿单独打乱顺序。
-- =============================================================================
-- ============================================
-- 居家康复和远程随访管理平台 - 完整数据库脚本 v1.0
-- ============================================
-- 版本号：1.0
-- 说明：
-- 1. 本脚本包含完整的数据库表结构（共23张表，与当前后端实体一致；不含已下线的 AI 咨询、健康知识、旧版 medication_reminder）和所有测试数据
-- 2. 包含基础表结构、v2.0升级表（患者分组）、管理端测试数据、患者端测试数据
-- 3. 可以直接在MySQL中执行，一次性完成数据库初始化
-- 4. 执行前请确保MySQL服务已启动
-- 5. 执行方式：在项目根目录执行 SOURCE database/init.sql; 或先 SOURCE database/schema.sql;
-- 
-- 数据库表结构：
--   - 临床与随访等业务表；系统 RBAC 与 sys_config/sys_dict
--   - v2.0：patient_group、patient_group_member
--   - follow_up_plan 含 cron_expression 字段
-- 
-- 测试数据：
--   - 5条患者数据
--   - 2条医生数据
--   - 5条患者档案数据
--   - 10条随访记录数据
--   - 8条随访计划数据
--   - 12条随访任务数据
--   - 健康数据、健康指标、风险评估等
--   - 用药提醒（规则/实例/模板）相关演示数据入口见 init 后续脚本
-- ============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 一、创建数据库（如果不存在）
-- ============================================
CREATE DATABASE IF NOT EXISTS `slow_disease` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `slow_disease`;

-- ============================================
-- 二、创建所有业务表（含 v2.0 患者分组表；不含已移除的 AI 咨询、健康知识、旧版 medication_reminder）
-- ============================================

-- ----------------------------
-- Table structure for disease_type
-- ----------------------------
DROP TABLE IF EXISTS `disease_type`;
CREATE TABLE `disease_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `disease_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `disease_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `status` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_9p0toutar1u1l52x38496ufbx`(`disease_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '疾病类型字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for doctor
-- ----------------------------
DROP TABLE IF EXISTS `doctor`;
CREATE TABLE `doctor`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_time` datetime(6) NOT NULL,
  `department` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `doctor_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `gender` int NOT NULL,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `specialty` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `status` int NOT NULL,
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_blskxy2piy1ycn3vb3g2uw1jd`(`doctor_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '医生信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for follow_up_plan
-- ----------------------------
DROP TABLE IF EXISTS `follow_up_plan`;
CREATE TABLE `follow_up_plan`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `auto_generate_task` int NOT NULL,
  `create_time` datetime(6) NOT NULL,
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `doctor_id` bigint NOT NULL,
  `end_date` date NULL DEFAULT NULL,
  `frequency` int NOT NULL,
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL COMMENT 'Cron表达式（用于自定义调度规则）',
  `next_follow_up_date` date NOT NULL,
  `patient_record_id` bigint NOT NULL,
  `plan_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `plan_status` int NOT NULL,
  `plan_type` int NOT NULL,
  `start_date` date NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKca1v15wjv7wx227avweelxs1c`(`doctor_id` ASC) USING BTREE,
  INDEX `FKapa2n108035qu3futeen9fox5`(`patient_record_id` ASC) USING BTREE,
  CONSTRAINT `FKapa2n108035qu3futeen9fox5` FOREIGN KEY (`patient_record_id`) REFERENCES `patient_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKca1v15wjv7wx227avweelxs1c` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '随访计划表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for follow_up_record
-- ----------------------------
DROP TABLE IF EXISTS `follow_up_record`;
CREATE TABLE `follow_up_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `auxiliary_examination` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `chief_complaint` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `diagnosis` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `doctor_id` bigint NOT NULL,
  `follow_up_date` date NOT NULL,
  `follow_up_method` int NOT NULL,
  `follow_up_result` int NOT NULL,
  `lifestyle_guidance` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `medical_advice` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `next_follow_up_date` date NULL DEFAULT NULL,
  `patient_record_id` bigint NOT NULL,
  `physical_examination` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `present_illness` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `treatment_plan` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKheik8spjfj5tdppbij9da587g`(`doctor_id` ASC) USING BTREE,
  INDEX `FKawej9r7rvecwl44sga8knd32u`(`patient_record_id` ASC) USING BTREE,
  CONSTRAINT `FKawej9r7rvecwl44sga8knd32u` FOREIGN KEY (`patient_record_id`) REFERENCES `patient_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKheik8spjfj5tdppbij9da587g` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '随访记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for follow_up_task
-- ----------------------------
DROP TABLE IF EXISTS `follow_up_task`;
CREATE TABLE `follow_up_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `apply_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `apply_status` int NOT NULL DEFAULT 4 COMMENT '申请状态：1-待患者审核，2-患者已通过，3-患者已拒绝，4-无需审核（直接执行）',
  `complete_time` datetime(6) NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `doctor_id` bigint NOT NULL,
  `evaluation_score` int NULL DEFAULT NULL,
  `follow_up_plan_id` bigint NOT NULL,
  `follow_up_record_id` bigint NULL DEFAULT NULL,
  `patient_confirm_status` int NULL DEFAULT NULL COMMENT '患者确认状态：1-待确认，2-已确认，3-已拒绝',
  `patient_confirm_time` datetime(6) NULL DEFAULT NULL,
  `patient_evaluation` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `patient_record_id` bigint NOT NULL,
  `patient_reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `priority` int NOT NULL,
  `task_date` date NOT NULL,
  `task_status` int NOT NULL,
  `task_type` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKhc713r4ayddekb3rbhyg1uktj`(`doctor_id` ASC) USING BTREE,
  INDEX `FKbq2d72yt90khpms5lrsuj9lk4`(`follow_up_plan_id` ASC) USING BTREE,
  CONSTRAINT `FKbq2d72yt90khpms5lrsuj9lk4` FOREIGN KEY (`follow_up_plan_id`) REFERENCES `follow_up_plan` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKhc713r4ayddekb3rbhyg1uktj` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '随访任务表（计划生成、患者确认与执行）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for health_data
-- ----------------------------
DROP TABLE IF EXISTS `health_data`;
CREATE TABLE `health_data`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_time` datetime(6) NOT NULL,
  `data_type` int NOT NULL,
  `data_value` decimal(10, 2) NOT NULL,
  `is_normal` int NULL DEFAULT NULL,
  `measure_scene` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `measure_time` datetime(6) NOT NULL,
  `patient_id` bigint NOT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `risk_level` int NULL DEFAULT NULL,
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKobsamynibsrap8ll4a1pelcm7`(`patient_id` ASC) USING BTREE,
  CONSTRAINT `FKobsamynibsrap8ll4a1pelcm7` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '患者健康数据表（血压、血糖等自测数据）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for health_indicator
-- ----------------------------
DROP TABLE IF EXISTS `health_indicator`;
CREATE TABLE `health_indicator`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `create_time` datetime(6) NOT NULL,
  `follow_up_record_id` bigint NOT NULL,
  `indicator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `indicator_type` int NOT NULL,
  `indicator_value` decimal(10, 2) NOT NULL,
  `is_normal` int NULL DEFAULT NULL,
  `measure_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `record_date` date NOT NULL,
  `reference_range` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKj75r2w2qbkcvsspd5fbrlwl3v`(`follow_up_record_id` ASC) USING BTREE,
  CONSTRAINT `FKj75r2w2qbkcvsspd5fbrlwl3v` FOREIGN KEY (`follow_up_record_id`) REFERENCES `follow_up_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '随访健康指标表（随访时记录的检验/检查指标）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for health_risk_assessment
-- ----------------------------
DROP TABLE IF EXISTS `health_risk_assessment`;
CREATE TABLE `health_risk_assessment`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `assessment_date` date NOT NULL,
  `assessment_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  `assessment_type` int NOT NULL,
  `blood_pressure_risk` int NULL DEFAULT NULL,
  `blood_sugar_risk` int NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `doctor_id` bigint NULL DEFAULT NULL,
  `main_risk_factors` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `medication_compliance_risk` int NULL DEFAULT NULL,
  `overall_risk_level` int NOT NULL,
  `patient_id` bigint NOT NULL,
  `patient_record_id` bigint NOT NULL,
  `recommendations` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL,
  `report_generated` int NOT NULL,
  `risk_score` decimal(5, 2) NOT NULL,
  `weight_risk` int NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK2vyx16rxb4nyn10llgmde4hmq`(`doctor_id` ASC) USING BTREE,
  INDEX `FKfe2oh4t2ap0vd3qe3kk9y5tox`(`patient_id` ASC) USING BTREE,
  CONSTRAINT `FK2vyx16rxb4nyn10llgmde4hmq` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKfe2oh4t2ap0vd3qe3kk9y5tox` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '健康风险评估表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for medication_record
-- ----------------------------
DROP TABLE IF EXISTS `medication_record`;
CREATE TABLE `medication_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `adverse_reaction` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `compliance` int NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `dosage` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `end_date` date NULL DEFAULT NULL,
  `follow_up_record_id` bigint NOT NULL,
  `frequency` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `is_long_term` int NOT NULL,
  `medication_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `medication_status` int NOT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `specification` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `start_date` date NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKbupk2tl2bjlm37juy6dfhcfh6`(`follow_up_record_id` ASC) USING BTREE,
  CONSTRAINT `FKbupk2tl2bjlm37juy6dfhcfh6` FOREIGN KEY (`follow_up_record_id`) REFERENCES `follow_up_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '随访用药记录表（关联随访记录的用药方案）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for medication_reminder_rule
-- ----------------------------
DROP TABLE IF EXISTS `medication_reminder_instance`;
DROP TABLE IF EXISTS `medication_reminder_rule`;
CREATE TABLE `medication_reminder_rule`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `doctor_id` bigint NOT NULL,
  `rule_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `medication_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `dosage` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `disease_type_id` bigint NULL DEFAULT NULL,
  `min_age` int NULL DEFAULT NULL,
  `max_age` int NULL DEFAULT NULL,
  `risk_level` int NULL DEFAULT NULL,
  `patient_group_id` bigint NULL DEFAULT NULL,
  `repeat_interval_minutes` int NOT NULL,
  `max_repeat_count` int NOT NULL,
  `status` int NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NULL DEFAULT NULL,
  `next_fire_time` datetime(6) NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_rule_status`(`status` ASC) USING BTREE,
  INDEX `idx_rule_doctor_id`(`doctor_id` ASC) USING BTREE,
  INDEX `idx_rule_disease_type`(`disease_type_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '用药提醒规则表（Cron 与重复策略）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for medication_reminder_instance
-- ----------------------------
CREATE TABLE `medication_reminder_instance`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `rule_id` bigint NOT NULL,
  `patient_id` bigint NOT NULL,
  `cycle_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `attempt_index` int NOT NULL,
  `due_time` datetime(6) NOT NULL,
  `sent_time` datetime(6) NOT NULL,
  `remind_status` int NOT NULL,
  `taken_result` int NULL DEFAULT NULL,
  `patient_submit_time` datetime(6) NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_instance_patient`(`patient_id` ASC) USING BTREE,
  INDEX `idx_instance_rule`(`rule_id` ASC) USING BTREE,
  INDEX `idx_instance_cycle`(`cycle_id` ASC) USING BTREE,
  CONSTRAINT `FK_mri_rule` FOREIGN KEY (`rule_id`) REFERENCES `medication_reminder_rule` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FK_mri_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '用药提醒实例表（规则触发的单次提醒执行记录）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for medication_reminder_template
-- ----------------------------
DROP TABLE IF EXISTS `medication_reminder_template`;
CREATE TABLE `medication_reminder_template`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `template_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `medication_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `dosage` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `cron_expression` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `disease_type_id` bigint NULL DEFAULT NULL,
  `risk_level` int NULL DEFAULT NULL,
  `repeat_interval_minutes` int NOT NULL,
  `max_repeat_count` int NOT NULL,
  `sort_order` int NOT NULL,
  `status` int NOT NULL,
  `create_time` datetime(6) NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_template_status`(`status` ASC) USING BTREE,
  INDEX `idx_template_sort`(`sort_order` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '用药提醒模板表（医护可套用的标准提醒方案）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for patient
-- ----------------------------
DROP TABLE IF EXISTS `patient`;
CREATE TABLE `patient`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `age` int NULL DEFAULT NULL,
  `birth_date` date NOT NULL,
  `create_time` datetime(6) NOT NULL,
  `emergency_contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `emergency_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `gender` int NOT NULL,
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `insurance_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `insurance_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `occupation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `patient_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `status` int NOT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_anxpyipt3fehx0bsok2jqw5r5`(`patient_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '患者基本信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for patient_record
-- ----------------------------
DROP TABLE IF EXISTS `patient_record`;
CREATE TABLE `patient_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `allergy_history` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `condition_description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `create_time` datetime(6) NOT NULL,
  `diagnosis_date` date NOT NULL,
  `disease_type_id` bigint NOT NULL,
  `doctor_id` bigint NOT NULL,
  `family_history` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `follow_up_frequency` int NULL DEFAULT NULL,
  `initial_symptoms` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `next_follow_up_date` date NULL DEFAULT NULL,
  `patient_id` bigint NOT NULL,
  `record_status` int NOT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NULL DEFAULT NULL,
  `update_time` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKotbyslxur8oxmt002bk7m1beo`(`disease_type_id` ASC) USING BTREE,
  INDEX `FK9u8su3spdflo52m4jsyqla394`(`doctor_id` ASC) USING BTREE,
  INDEX `FKn49dwqxnesthy865r5fipg06i`(`patient_id` ASC) USING BTREE,
  CONSTRAINT `FK9u8su3spdflo52m4jsyqla394` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKn49dwqxnesthy865r5fipg06i` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKotbyslxur8oxmt002bk7m1beo` FOREIGN KEY (`disease_type_id`) REFERENCES `disease_type` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_bin COMMENT = '患者档案表（患者与疾病维度的诊疗档案）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置值',
  `config_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置描述',
  `config_type` int NOT NULL DEFAULT 1 COMMENT '配置类型：1-字符串，2-数字，3-布尔值，4-JSON',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NOT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `config_key`(`config_key` ASC) USING BTREE,
  INDEX `idx_config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统参数配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `dict_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典类型代码（如：follow-up-method, risk-level）',
  `dict_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典类型名称',
  `dict_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典代码',
  `dict_value` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典值',
  `sort_order` int NULL DEFAULT NULL COMMENT '排序',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_dict_type`(`dict_type` ASC) USING BTREE,
  INDEX `idx_dict_code`(`dict_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '数据字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限代码（如：patient:view, follow-up:create）',
  `permission_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `permission_type` int NOT NULL COMMENT '权限类型：1-菜单，2-按钮，3-接口',
  `permission_path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限路径（菜单路径或接口路径）',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父权限ID',
  `sort_order` int NULL DEFAULT NULL COMMENT '排序',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NOT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `permission_code`(`permission_code` ASC) USING BTREE,
  INDEX `idx_permission_code`(`permission_code` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色代码（如：admin, doctor, patient）',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NOT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `role_code`(`role_code` ASC) USING BTREE,
  INDEX `idx_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL,
  `permission_id` bigint NOT NULL,
  `create_time` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_id` ASC, `permission_id` ASC) USING BTREE,
  UNIQUE INDEX `UKsait308gqqfqha9pd9vfkfdc8`(`role_id` ASC, `permission_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_permission_id`(`permission_id` ASC) USING BTREE,
  CONSTRAINT `FK9q28ewrhntqeipl1t04kh1be7` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKomxrs8a388bknvhjokh440waq` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（加密存储）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '真实姓名',
  `user_type` int NOT NULL COMMENT '用户类型：1-系统管理员，2-医生，3-患者',
  `doctor_id` bigint NULL DEFAULT NULL COMMENT '关联的医生ID（如果userType=2）',
  `patient_id` bigint NULL DEFAULT NULL COMMENT '关联的患者ID（如果userType=3）',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime NOT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  `create_time` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id` ASC, `role_id` ASC) USING BTREE,
  UNIQUE INDEX `UKmjo3l593cr1835oo1asuch8u`(`user_id` ASC, `role_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `FKb40xxfch70f5qnyfw8yme1n1s` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FKhh52n8vd4ny9ff4x9fb8v65qx` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- v2.0新增表：患者分组表
-- ----------------------------
DROP TABLE IF EXISTS `patient_group`;
CREATE TABLE `patient_group` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `group_name` VARCHAR(100) NOT NULL COMMENT '分组名称',
  `description` VARCHAR(500) COMMENT '分组描述',
  `group_type` INT NOT NULL DEFAULT 4 COMMENT '分组类型：1-按疾病类型，2-按风险等级，3-按医生，4-自定义',
  `doctor_id` BIGINT NOT NULL COMMENT '创建医生ID',
  `color` VARCHAR(20) DEFAULT '#409EFF' COMMENT '分组颜色',
  `patient_count` INT NOT NULL DEFAULT 0 COMMENT '患者数量',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-停用',
  `create_time` DATETIME NOT NULL,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  KEY `idx_doctor_id` (`doctor_id`),
  KEY `idx_status` (`status`),
  KEY `idx_group_type` (`group_type`),
  CONSTRAINT `FK_patient_group_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者分组表';

-- ----------------------------
-- v2.0新增表：患者分组成员表
-- ----------------------------
DROP TABLE IF EXISTS `patient_group_member`;
CREATE TABLE `patient_group_member` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `group_id` BIGINT NOT NULL COMMENT '分组ID',
  `patient_id` BIGINT NOT NULL COMMENT '患者ID',
  `join_time` DATETIME NOT NULL COMMENT '加入时间',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_patient` (`group_id`, `patient_id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_patient_id` (`patient_id`),
  KEY `idx_join_time` (`join_time`),
  CONSTRAINT `FK_patient_group_member_group` FOREIGN KEY (`group_id`) REFERENCES `patient_group` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `FK_patient_group_member_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者分组成员表';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 三、插入初始基础数据
-- ============================================

-- ----------------------------
-- 3.1 插入患者数据（5条测试患者）
-- ----------------------------
INSERT INTO `patient` (`patient_no`, `name`, `gender`, `birth_date`, `age`, `id_card`, `phone`, `emergency_contact`, `emergency_phone`, `address`, `occupation`, `insurance_type`, `insurance_no`, `status`, `create_time`) VALUES
('P2024001', '赵明轩', 1, '1975-05-15', 49, '110101197505151234', '13800138001', '吴佳宁', '13900139001', '北京市朝阳区XX街道XX号', '工程师', '1', 'YB001234567890', 1, NOW()),
('P2024002', '钱思远', 2, '1968-08-20', 56, '110101196808201234', '13800138002', '郑思琪', '13900139002', '北京市海淀区XX街道XX号', '教师', '1', 'YB001234567891', 1, NOW()),
('P2024003', '孙若涵', 1, '1955-12-10', 69, '110101195512101234', '13800138003', '王景行', '13900139003', '北京市西城区XX街道XX号', '退休', '1', 'YB001234567892', 1, NOW()),
('P2024004', '李泽宇', 2, '1972-03-25', 52, '110101197203251234', '13800138004', '陈雨桐', '13900139004', '北京市东城区XX街道XX号', '会计', '1', 'YB001234567893', 1, NOW()),
('P2024005', '周静雯', 1, '1980-07-08', 44, '110101198007081234', '13800138005', '刘明哲', '13900139005', '北京市丰台区XX街道XX号', '销售', '1', 'YB001234567894', 1, NOW())
ON DUPLICATE KEY UPDATE `name`=`name`;

-- ----------------------------
-- 3.2 插入医生数据
-- ----------------------------
INSERT INTO `doctor` (`doctor_no`, `name`, `gender`, `title`, `department`, `phone`, `email`, `specialty`, `status`, `create_time`) VALUES
('D001', '张文华', 1, '主任医师', '心内科', '13800138001', 'doctor1@hospital.com', '心血管疾病', 1, NOW()),
('D002', '李晓芳', 2, '副主任医师', '内分泌科', '13800138002', 'doctor2@hospital.com', '糖尿病', 1, NOW())
ON DUPLICATE KEY UPDATE `name`=`name`;

-- ----------------------------
-- 3.3 插入疾病类型数据
-- ----------------------------
INSERT INTO `disease_type` (`disease_code`, `disease_name`, `category`, `description`, `status`, `create_time`) VALUES
('HT001', '高血压', '心血管', '原发性高血压，需要长期随访管理', 1, NOW()),
('DM001', '2型糖尿病', '内分泌', '2型糖尿病，需要定期监测血糖', 1, NOW()),
('CHD001', '冠心病', '心血管', '冠状动脉粥样硬化性心脏病', 1, NOW()),
('CKD001', '慢性肾病', '肾脏', '慢性肾脏疾病，需要定期检查肾功能', 1, NOW()),
('COPD001', '慢性阻塞性肺疾病', '呼吸系统', 'COPD，需要长期管理', 1, NOW())
ON DUPLICATE KEY UPDATE `disease_name`=`disease_name`;

-- ----------------------------
-- 3.4 插入系统用户（管理员和医生账号）
-- ----------------------------
-- 密码：123456，MD5加密后：e10adc3949ba59abbe56e057f20f883e
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `user_type`, `phone`, `email`, `status`, `create_time`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '科室主任', 1, '13800138000', 'admin@hospital.com', 1, NOW()),
('doctor1', 'e10adc3949ba59abbe56e057f20f883e', '张文华', 2, '13800138001', 'doctor1@hospital.com', 1, NOW()),
('doctor2', 'e10adc3949ba59abbe56e057f20f883e', '李晓芳', 2, '13800138002', 'doctor2@hospital.com', 1, NOW())
ON DUPLICATE KEY UPDATE `real_name`=`real_name`, `update_time`=NOW();

-- 更新医生账号关联的医生ID
UPDATE `sys_user` u
INNER JOIN `doctor` d ON d.doctor_no = 'D001'
SET u.doctor_id = d.id, u.update_time = NOW()
WHERE u.username = 'doctor1' AND d.id IS NOT NULL;

UPDATE `sys_user` u
INNER JOIN `doctor` d ON d.doctor_no = 'D002'
SET u.doctor_id = d.id, u.update_time = NOW()
WHERE u.username = 'doctor2' AND d.id IS NOT NULL;

-- ----------------------------
-- 3.4a 患者登录账号（sys_user.user_type=3）
-- 用户名=患者编号；密码=身份证号后 6 位经 MD5（小写十六进制），与后端 AuthService 一致
-- ----------------------------
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `user_type`, `patient_id`, `phone`, `status`, `create_time`)
SELECT p.`patient_no`, LOWER(MD5(RIGHT(TRIM(p.`id_card`), 6))), p.`name`, 3, p.`id`, p.`phone`, 1, NOW()
FROM `patient` p
WHERE p.`status` = 1
  AND NOT EXISTS (SELECT 1 FROM `sys_user` u WHERE u.`username` = p.`patient_no`);

-- ----------------------------
-- 3.5 插入系统角色
-- ----------------------------
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`, `status`, `create_time`) VALUES
('admin', '科室主任', '科室主任（主任医生端），负责医生管理与全院数据统计', 1, NOW()),
('doctor', '医生', '医生角色，可以管理患者档案和随访记录', 1, NOW()),
('patient', '患者', '患者角色，可以查看自己的健康档案和随访记录', 1, NOW())
ON DUPLICATE KEY UPDATE `role_name`=`role_name`;

-- ----------------------------
-- 3.6 插入数据字典
-- ----------------------------
INSERT INTO `sys_dict` (`dict_type`, `dict_type_name`, `dict_code`, `dict_value`, `sort_order`, `status`, `create_time`) VALUES
('follow-up-method', '随访方式', '1', '门诊', 1, 1, NOW()),
('follow-up-method', '随访方式', '2', '电话', 2, 1, NOW()),
('follow-up-method', '随访方式', '3', '上门', 3, 1, NOW()),
('follow-up-method', '随访方式', '4', '网络', 4, 1, NOW()),
('risk-level', '风险等级', '1', '低风险', 1, 1, NOW()),
('risk-level', '风险等级', '2', '中风险', 2, 1, NOW()),
('risk-level', '风险等级', '3', '高风险', 3, 1, NOW()),
('risk-level', '风险等级', '4', '极高风险', 4, 1, NOW()),
('apply-status', '申请状态', '1', '待患者审核', 1, 1, NOW()),
('apply-status', '申请状态', '2', '患者已通过', 2, 1, NOW()),
('apply-status', '申请状态', '3', '患者已拒绝', 3, 1, NOW()),
('apply-status', '申请状态', '4', '无需审核', 4, 1, NOW())
ON DUPLICATE KEY UPDATE `dict_value`=`dict_value`;

-- ----------------------------
-- 3.7 插入系统配置
-- ----------------------------
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_name`, `description`, `config_type`, `status`, `create_time`) VALUES
('ai.provider', 'openai', 'AI服务提供商', 'AI大模型服务提供商：openai, aliyun, baidu等', 1, 1, NOW()),
('ai.model', 'gpt-3.5-turbo', 'AI模型名称', '使用的AI模型名称', 1, 1, NOW()),
('assessment.auto.enabled', 'true', '自动评估开关', '是否启用自动健康评估', 3, 1, NOW()),
('assessment.interval.days', '30', '评估间隔天数', '自动健康评估的间隔天数', 2, 1, NOW())
ON DUPLICATE KEY UPDATE `config_value`=`config_value`;

-- ----------------------------
-- 3.8 插入患者档案（基于现有患者）
-- ----------------------------
-- 获取患者和医生ID
SET @patient1_id = (SELECT id FROM patient WHERE patient_no = 'P2024001' LIMIT 1);
SET @patient2_id = (SELECT id FROM patient WHERE patient_no = 'P2024002' LIMIT 1);
SET @patient3_id = (SELECT id FROM patient WHERE patient_no = 'P2024003' LIMIT 1);
SET @patient4_id = (SELECT id FROM patient WHERE patient_no = 'P2024004' LIMIT 1);
SET @patient5_id = (SELECT id FROM patient WHERE patient_no = 'P2024005' LIMIT 1);
SET @doctor1_id = (SELECT id FROM doctor WHERE doctor_no = 'D001' LIMIT 1);
SET @disease1_id = (SELECT id FROM disease_type WHERE disease_code = 'HT001' LIMIT 1);
SET @disease2_id = (SELECT id FROM disease_type WHERE disease_code = 'DM001' LIMIT 1);

-- 插入患者档案
INSERT INTO `patient_record` (`patient_id`, `disease_type_id`, `doctor_id`, `diagnosis_date`, `condition_description`, `initial_symptoms`, `family_history`, `allergy_history`, `follow_up_frequency`, `next_follow_up_date`, `record_status`, `create_time`) 
SELECT @patient1_id, IFNULL(@disease1_id, 1), IFNULL(@doctor1_id, 1), '2023-01-15', '原发性高血压，血压控制良好', '头痛、头晕', '父亲有高血压病史', '无', 30, DATE_ADD(NOW(), INTERVAL 15 DAY), 1, NOW()
WHERE @patient1_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM patient_record WHERE patient_id = @patient1_id);

INSERT INTO `patient_record` (`patient_id`, `disease_type_id`, `doctor_id`, `diagnosis_date`, `condition_description`, `initial_symptoms`, `family_history`, `allergy_history`, `follow_up_frequency`, `next_follow_up_date`, `record_status`, `create_time`) 
SELECT @patient2_id, IFNULL(@disease2_id, 1), IFNULL(@doctor1_id, 1), '2023-03-20', '2型糖尿病，血糖控制稳定', '多饮、多尿', '母亲有糖尿病病史', '青霉素过敏', 30, DATE_ADD(NOW(), INTERVAL 20 DAY), 1, NOW()
WHERE @patient2_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM patient_record WHERE patient_id = @patient2_id);

INSERT INTO `patient_record` (`patient_id`, `disease_type_id`, `doctor_id`, `diagnosis_date`, `condition_description`, `initial_symptoms`, `family_history`, `allergy_history`, `follow_up_frequency`, `next_follow_up_date`, `record_status`, `create_time`) 
SELECT @patient3_id, IFNULL(@disease1_id, 1), IFNULL(@doctor1_id, 1), '2023-05-10', '高血压初期，需要定期监测', '偶有头晕', '无', '无', 60, DATE_ADD(NOW(), INTERVAL 30 DAY), 1, NOW()
WHERE @patient3_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM patient_record WHERE patient_id = @patient3_id);

INSERT INTO `patient_record` (`patient_id`, `disease_type_id`, `doctor_id`, `diagnosis_date`, `condition_description`, `initial_symptoms`, `family_history`, `allergy_history`, `follow_up_frequency`, `next_follow_up_date`, `record_status`, `create_time`) 
SELECT @patient4_id, IFNULL(@disease2_id, 1), IFNULL(@doctor1_id, 1), '2023-07-05', '糖尿病，血糖波动较大', '视力模糊', '无', '无', 15, DATE_ADD(NOW(), INTERVAL 10 DAY), 1, NOW()
WHERE @patient4_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM patient_record WHERE patient_id = @patient4_id);

INSERT INTO `patient_record` (`patient_id`, `disease_type_id`, `doctor_id`, `diagnosis_date`, `condition_description`, `initial_symptoms`, `family_history`, `allergy_history`, `follow_up_frequency`, `next_follow_up_date`, `record_status`, `create_time`) 
SELECT @patient5_id, IFNULL(@disease1_id, 1), IFNULL(@doctor1_id, 1), '2023-09-12', '高血压，需要调整用药', '胸闷', '父亲有心脏病史', '无', 30, DATE_ADD(NOW(), INTERVAL 25 DAY), 1, NOW()
WHERE @patient5_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM patient_record WHERE patient_id = @patient5_id);

-- ============================================
-- 四、插入管理端功能补充数据
-- ============================================
-- 重新获取基础数据ID（用于后续数据插入）
SET @patient1_id = (SELECT id FROM patient WHERE patient_no = 'P2024001' LIMIT 1);
SET @patient2_id = (SELECT id FROM patient WHERE patient_no = 'P2024002' LIMIT 1);
SET @patient3_id = (SELECT id FROM patient WHERE patient_no = 'P2024003' LIMIT 1);
SET @patient4_id = (SELECT id FROM patient WHERE patient_no = 'P2024004' LIMIT 1);
SET @patient5_id = (SELECT id FROM patient WHERE patient_no = 'P2024005' LIMIT 1);

SET @doctor1_id = (SELECT id FROM doctor WHERE doctor_no = 'D001' LIMIT 1);
SET @doctor2_id = (SELECT id FROM doctor WHERE doctor_no = 'D002' LIMIT 1);

SET @disease1_id = (SELECT id FROM disease_type WHERE disease_code = 'HT001' LIMIT 1);
SET @disease2_id = (SELECT id FROM disease_type WHERE disease_code = 'DM001' LIMIT 1);

SET @record1_id = (SELECT id FROM patient_record WHERE patient_id = @patient1_id LIMIT 1);
SET @record2_id = (SELECT id FROM patient_record WHERE patient_id = @patient2_id LIMIT 1);
SET @record3_id = (SELECT id FROM patient_record WHERE patient_id = @patient3_id LIMIT 1);
SET @record4_id = (SELECT id FROM patient_record WHERE patient_id = @patient4_id LIMIT 1);
SET @record5_id = (SELECT id FROM patient_record WHERE patient_id = @patient5_id LIMIT 1);

-- 4.1 插入随访记录数据（10条）
INSERT INTO `follow_up_record` (
    `patient_record_id`, `follow_up_date`, `follow_up_method`, `doctor_id`,
    `chief_complaint`, `present_illness`, `physical_examination`, `auxiliary_examination`,
    `diagnosis`, `treatment_plan`, `medical_advice`, `lifestyle_guidance`,
    `next_follow_up_date`, `follow_up_result`, `remark`, `create_time`, `update_time`
) VALUES
(@record1_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 1, @doctor1_id,
 '血压控制良好，偶有轻微头痛', '患者自述近期血压稳定，按时服药', '血压：130/85mmHg，心率：72次/分', '血常规、尿常规正常',
 '原发性高血压，控制良好', '继续服用降压药，每日一次', '注意低盐饮食，适量运动', '建议每日步行30分钟，控制体重',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '患者依从性好', NOW(), NOW()),

(@record1_id, DATE_SUB(NOW(), INTERVAL 60 DAY), 2, @doctor1_id,
 '电话随访，患者自述情况良好', '血压稳定，无不适症状', '电话询问：血压正常，无异常', NULL,
 '原发性高血压，稳定', '继续当前治疗方案', '保持良好生活习惯', '注意监测血压',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '电话随访记录', NOW(), NOW()),

(@record2_id, DATE_SUB(NOW(), INTERVAL 25 DAY), 1, @doctor2_id,
 '血糖控制稳定，无不适', '患者自述血糖监测正常，按时用药', '血压：125/80mmHg，血糖：6.2mmol/L', '糖化血红蛋白：6.5%',
 '2型糖尿病，控制良好', '继续服用降糖药，监测血糖', '控制饮食，适量运动', '建议低糖饮食，每日监测血糖',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 1, '血糖控制良好', NOW(), NOW()),

(@record2_id, DATE_SUB(NOW(), INTERVAL 55 DAY), 1, @doctor2_id,
 '血糖略有波动', '患者自述餐后血糖偶尔偏高', '血压：128/82mmHg，血糖：7.8mmol/L', '糖化血红蛋白：6.8%',
 '2型糖尿病，血糖波动', '调整用药剂量，加强监测', '严格控制饮食', '建议餐后2小时监测血糖',
 DATE_ADD(NOW(), INTERVAL 20 DAY), 2, '需要加强血糖监测', NOW(), NOW()),

(@record3_id, DATE_SUB(NOW(), INTERVAL 40 DAY), 1, @doctor1_id,
 '偶有头晕，血压偏高', '患者自述近期偶有头晕症状', '血压：145/95mmHg，心率：78次/分', '心电图正常',
 '高血压初期，需要调整', '增加用药剂量，加强监测', '低盐饮食，控制体重', '建议每日监测血压，记录数据',
 DATE_ADD(NOW(), INTERVAL 20 DAY), 2, '需要调整治疗方案', NOW(), NOW()),

(@record4_id, DATE_SUB(NOW(), INTERVAL 15 DAY), 1, @doctor2_id,
 '血糖波动较大，视力模糊', '患者自述血糖控制不佳，视力下降', '血压：135/88mmHg，血糖：9.5mmol/L', '眼底检查：轻度病变',
 '2型糖尿病，血糖控制不佳', '调整用药方案，加强监测', '严格控制饮食，监测血糖', '建议眼科复查，控制血糖',
 DATE_ADD(NOW(), INTERVAL 10 DAY), 3, '需要紧急调整治疗方案', NOW(), NOW()),

(@record4_id, DATE_SUB(NOW(), INTERVAL 30 DAY), 2, @doctor2_id,
 '电话随访，血糖控制改善', '患者自述血糖监测有所改善', '电话询问：血糖监测正常', NULL,
 '2型糖尿病，控制改善', '继续当前治疗方案', '保持良好生活习惯', '继续监测血糖',
 DATE_ADD(NOW(), INTERVAL 15 DAY), 2, '电话随访记录', NOW(), NOW()),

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

-- 4.2 插入随访计划数据（8条）
INSERT INTO `follow_up_plan` (
    `patient_record_id`, `plan_name`, `plan_type`, `start_date`, `end_date`,
    `frequency`, `cron_expression`, `next_follow_up_date`, `doctor_id`, `plan_status`,
    `auto_generate_task`, `description`, `create_time`, `update_time`
) VALUES
(@record1_id, '高血压定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY),
 30, NULL, DATE_ADD(NOW(), INTERVAL 30 DAY), @doctor1_id, 1,
 1, '每月定期随访，监测血压控制情况', NOW(), NOW()),

(@record2_id, '糖尿病定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_ADD(NOW(), INTERVAL 120 DAY),
 30, NULL, DATE_ADD(NOW(), INTERVAL 30 DAY), @doctor2_id, 1,
 1, '每月定期随访，监测血糖控制情况', NOW(), NOW()),

(@record2_id, '糖尿病专项检查计划', 3, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY),
 90, NULL, DATE_ADD(NOW(), INTERVAL 90 DAY), @doctor2_id, 1,
 1, '每季度进行糖化血红蛋白等专项检查', NOW(), NOW()),

(@record3_id, '高血压定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY),
 30, NULL, DATE_ADD(NOW(), INTERVAL 20 DAY), @doctor1_id, 1,
 1, '每月定期随访，监测血压', NOW(), NOW()),

(@record4_id, '糖尿病紧急随访计划', 2, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY),
 15, NULL, DATE_ADD(NOW(), INTERVAL 10 DAY), @doctor2_id, 1,
 1, '血糖控制不佳，需要加强随访', NOW(), NOW()),

(@record4_id, '糖尿病定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY),
 30, NULL, DATE_ADD(NOW(), INTERVAL 15 DAY), @doctor2_id, 1,
 1, '每月定期随访，监测血糖', NOW(), NOW()),

(@record5_id, '高血压定期随访计划', 1, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY),
 30, NULL, DATE_ADD(NOW(), INTERVAL 15 DAY), @doctor1_id, 1,
 1, '每月定期随访，监测血压', NOW(), NOW()),

(@record5_id, '高血压专项检查计划', 3, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_ADD(NOW(), INTERVAL 45 DAY),
 60, NULL, DATE_ADD(NOW(), INTERVAL 60 DAY), @doctor1_id, 1,
 1, '每2个月进行心电图等专项检查', NOW(), NOW())

ON DUPLICATE KEY UPDATE `update_time`=NOW();

-- ============================================
-- 五、脚本执行完成说明
-- ============================================
-- 本脚本已包含：
--   1. 23 张表的完整结构（与后端 JPA 实体一致）
--   2. 基础测试数据（患者、医生、档案等）
--   3. 管理端补充数据（随访记录、随访计划）
-- 
-- 注意：完整联调数据请执行 database/init.sql（会接着执行 database/seed.sql）
-- 
-- 测试账号：
--   管理员：admin / 123456
--   医生：doctor1、doctor2 / 123456
--   患者：用户名为患者编号；密码为演示身份证号后 6 位（见患者主数据 id_card，执行数据维护脚本后与文档一致）
-- ============================================


-- =============================================================================
-- （以下为原 02_migrate_v2.sql，幂等增量）
-- =============================================================================
-- 系统升级脚本 v2.0（幂等，兼容未实现 IF NOT EXISTS 的 MySQL 版本）
-- 说明：01 已含患者分组表时，此处 CREATE TABLE IF NOT EXISTS 不报错；以下为增量列/索引。

USE `slow_disease`;

-- 1. 患者分组（若 01 未执行过，此处补表）
CREATE TABLE IF NOT EXISTS `patient_group` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `group_name` VARCHAR(100) NOT NULL COMMENT '分组名称',
  `description` VARCHAR(500) COMMENT '分组描述',
  `group_type` INT NOT NULL DEFAULT 4 COMMENT '分组类型：1-按疾病类型，2-按风险等级，3-按医生，4-自定义',
  `doctor_id` BIGINT NOT NULL COMMENT '创建医生ID',
  `color` VARCHAR(20) DEFAULT '#409EFF' COMMENT '分组颜色',
  `patient_count` INT NOT NULL DEFAULT 0 COMMENT '患者数量',
  `status` INT NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-停用',
  `create_time` DATETIME NOT NULL,
  `update_time` DATETIME,
  PRIMARY KEY (`id`),
  KEY `idx_doctor_id` (`doctor_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者分组表';

CREATE TABLE IF NOT EXISTS `patient_group_member` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `group_id` BIGINT NOT NULL COMMENT '分组ID',
  `patient_id` BIGINT NOT NULL COMMENT '患者ID',
  `join_time` DATETIME NOT NULL COMMENT '加入时间',
  `remark` VARCHAR(500) COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_patient` (`group_id`, `patient_id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_patient_id` (`patient_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者分组成员表';

-- 2. follow_up_plan.cron_expression（列已存在则跳过）
SET @db := DATABASE();
SET @need_cron := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'follow_up_plan' AND COLUMN_NAME = 'cron_expression'
);
SET @sql_cron := IF(@need_cron = 0,
  'ALTER TABLE `follow_up_plan` ADD COLUMN `cron_expression` VARCHAR(100) NULL COMMENT ''Cron表达式（用于自定义调度规则）'' AFTER `frequency`',
  'SELECT 1');
PREPARE ps_cron FROM @sql_cron;
EXECUTE ps_cron;
DEALLOCATE PREPARE ps_cron;

-- 3. 索引（已存在则跳过）
SET @need_idx_gt := (
  SELECT COUNT(*) FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'patient_group' AND INDEX_NAME = 'idx_group_type'
);
SET @sql_idx_gt := IF(@need_idx_gt = 0,
  'ALTER TABLE `patient_group` ADD INDEX `idx_group_type` (`group_type`)',
  'SELECT 1');
PREPARE ps_idx_gt FROM @sql_idx_gt;
EXECUTE ps_idx_gt;
DEALLOCATE PREPARE ps_idx_gt;

SET @need_idx_jt := (
  SELECT COUNT(*) FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'patient_group_member' AND INDEX_NAME = 'idx_join_time'
);
SET @sql_idx_jt := IF(@need_idx_jt = 0,
  'ALTER TABLE `patient_group_member` ADD INDEX `idx_join_time` (`join_time`)',
  'SELECT 1');
PREPARE ps_idx_jt FROM @sql_idx_jt;
EXECUTE ps_idx_jt;
DEALLOCATE PREPARE ps_idx_jt;

-- 4. 清理已下线模块遗留表（旧库升级后执行；新库由 01 已不再创建）
DROP TABLE IF EXISTS `ai_consultation`;
DROP TABLE IF EXISTS `health_knowledge`;
DROP TABLE IF EXISTS `medication_reminder`;
