package com.oralstar.scheduler;

import com.oralstar.service.TrialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 试用期到期检查定时任务
 * 每日凌晨1点执行，检查并处理所有试用期到期的用户
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TrialExpireScheduler {

    private final TrialService trialService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 每日凌晨1点执行试用期检查
     * cron表达式：秒 分 时 日 月 周
     * "0 0 1 * * ?" 表示每天凌晨1:00:00执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkTrialExpire() {
        String startTime = LocalDateTime.now().format(FORMATTER);
        log.info("========== 试用期检查定时任务开始 ==========");
        log.info("执行时间: {}", startTime);
        
        try {
            int processedCount = trialService.processExpiredTrialUsers();
            
            String endTime = LocalDateTime.now().format(FORMATTER);
            log.info("处理完成: 处理用户数={}", processedCount);
            log.info("结束时间: {}", endTime);
            log.info("========== 试用期检查定时任务结束 ==========");
            
        } catch (Exception e) {
            log.error("试用期检查定时任务执行失败: {}", e.getMessage(), e);
            log.info("========== 试用期检查定时任务异常结束 ==========");
        }
    }

    /**
     * 手动触发试用期检查（用于测试或紧急处理）
     * 
     * @return 处理的用户数量
     */
    public int triggerManually() {
        log.info("手动触发试用期检查...");
        return trialService.processExpiredTrialUsers();
    }
}
