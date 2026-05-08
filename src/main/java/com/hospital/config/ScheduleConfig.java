package com.hospital.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务配置类
 * 启用Spring的定时任务功能
 */
@Configuration
@EnableScheduling
public class ScheduleConfig {
    // 定时任务配置
    // FollowUpPlanService中的autoGenerateTasks方法会自动执行
}

