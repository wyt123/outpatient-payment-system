package com.hospital.payment.controller;

import com.hospital.payment.common.Result;
import com.hospital.payment.service.WindowOnlineStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 窗口在线状态检测控制器
 */
@Slf4j
@RestController
@RequestMapping("/window-online-status")
public class WindowOnlineStatusController {

    @Autowired
    private WindowOnlineStatusService windowOnlineStatusService;

    /**
     * 手动触发检测所有窗口在线状态
     * 需要管理员权限
     */
    @PostMapping("/check")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> manualCheckAllWindowsOnlineStatus() {
        try {
            log.info("手动触发检测所有窗口在线状态");
            windowOnlineStatusService.checkAllWindowsOnlineStatus();
            return Result.success();
        } catch (Exception e) {
            log.error("手动触发检测所有窗口在线状态失败", e);
            return Result.error("检测失败：" + e.getMessage());
        }
    }

    /**
     * 检测单个窗口的在线状态
     * @param windowId 窗口ID
     * @return 检测结果
     */
    @PostMapping("/check/{windowId}")
    public Result<Boolean> checkWindowOnlineStatus(@PathVariable Long windowId) {
        try {
            log.info("手动触发检测窗口[{}]在线状态", windowId);
            boolean isOnline = windowOnlineStatusService.checkWindowOnlineStatusById(windowId);
            return Result.success(isOnline);
        } catch (Exception e) {
            log.error("检测窗口[{}]在线状态失败", windowId, e);
            return Result.error("检测失败：" + e.getMessage());
        }
    }
}
