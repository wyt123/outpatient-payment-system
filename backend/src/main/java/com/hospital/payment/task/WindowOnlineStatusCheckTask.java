package com.hospital.payment.task;

import com.hospital.payment.service.WindowOnlineStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 窗口在线状态检测定时任务
 */
@Slf4j
@Component
public class WindowOnlineStatusCheckTask {

    @Autowired
    private WindowOnlineStatusService windowOnlineStatusService;

    /**
     * 定时检测窗口在线状态
     * 每5分钟执行一次（cron表达式：每5分钟的第0秒执行）
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkAllWindowsOnlineStatus() {
        log.info("定时任务开始：检测所有窗口在线状态");
        try {
            windowOnlineStatusService.checkAllWindowsOnlineStatus();
            log.info("定时任务完成：检测所有窗口在线状态");
        } catch (Exception e) {
            log.error("定时任务执行失败：检测所有窗口在线状态", e);
        }
    }
}
