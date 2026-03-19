package com.oralstar.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务配置类
 * 启用Spring定时任务功能
 */
@Configuration
@EnableScheduling
public class SchedulerConfig {
    // 通过 @EnableScheduling 注解启用定时任务
    // 具体的定时任务在各个 Scheduler 类中使用 @Scheduled 注解定义
}
