package com.hospital.payment.service.impl;

import com.hospital.payment.entity.Window;
import com.hospital.payment.mapper.WindowMapper;
import com.hospital.payment.service.WindowOnlineStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 窗口在线状态检测服务实现类
 */
@Slf4j
@Service
public class WindowOnlineStatusServiceImpl implements WindowOnlineStatusService {

    @Autowired
    private WindowMapper windowMapper;

    /**
     * Ping超时时间（毫秒），默认3000ms
     */
    @Value("${window.check.timeout:3000}")
    private Integer checkTimeout;

    /**
     * Ping重试次数，默认2次
     */
    @Value("${window.check.retry-count:2}")
    private Integer retryCount;

    /**
     * Ping重试间隔（毫秒），默认1000ms
     */
    @Value("${window.check.retry-interval:1000}")
    private Integer retryInterval;

    /**
     * 检测所有窗口的在线状态
     */
    @Override
    public void checkAllWindowsOnlineStatus() {
        try {
            log.info("开始检测所有窗口在线状态");

            List<Window> windows = windowMapper.selectAllWindows();
            if (windows == null || windows.isEmpty()) {
                log.info("没有需要检测的窗口");
                return;
            }

            int onlineCount = 0;
            int offlineCount = 0;

            for (Window window : windows) {
                try {
                    boolean isOnline = checkWindowOnlineStatus(window);
                    Integer newStatus = isOnline ? 1 : 0;

                    updateWindowOnlineStatus(window.getId(), newStatus);

                    if (isOnline) {
                        onlineCount++;
                        log.info("窗口[{}]({}) 在线", window.getWindowCode(), window.getCashierIpAddress());
                    } else {
                        offlineCount++;
                        log.info("窗口[{}]({}) 离线", window.getWindowCode(), window.getCashierIpAddress());
                    }
                } catch (Exception e) {
                    log.error("检测窗口[{}]在线状态失败", window.getWindowCode(), e);
                    updateWindowOnlineStatus(window.getId(), 0);
                    offlineCount++;
                }
            }

            log.info("窗口在线状态检测完成，共{}个窗口，在线{}个，离线{}个", windows.size(), onlineCount, offlineCount);
        } catch (Exception e) {
            log.error("检测所有窗口在线状态失败", e);
        }
    }

    /**
     * 检测单个窗口的在线状态
     * @param window 窗口信息
     * @return 是否在线
     */
    private boolean checkWindowOnlineStatus(Window window) {
        if (window == null || window.getCashierIpAddress() == null || window.getCashierIpAddress().trim().isEmpty()) {
            log.warn("窗口信息或IP地址为空，判定为离线");
            return false;
        }

        String ipAddress = window.getCashierIpAddress().trim();

        try {
            log.debug("开始检测窗口[{}]({})在线状态", window.getWindowCode(), ipAddress);
            
            boolean isOnline = pingIpAddress(ipAddress);
            
            log.debug("窗口[{}]({})检测完成，状态：{}", window.getWindowCode(), ipAddress, isOnline ? "在线" : "离线");
            
            return isOnline;
        } catch (Exception e) {
            log.warn("检测窗口[{}]({})在线状态失败：{}", window.getWindowCode(), ipAddress, e.getMessage());
            return false;
        }
    }

    /**
     * 使用ping命令检测IP地址是否在线
     * @param ipAddress IP地址
     * @return 是否在线
     */
    private boolean pingIpAddress(String ipAddress) {
        int attempt = 0;
        
        while (attempt <= retryCount) {
            try {
                attempt++;
                
                if (attempt > 1) {
                    log.debug("第{}次尝试ping IP：{}", attempt, ipAddress);
                    Thread.sleep(retryInterval);
                }
                
                boolean result = executePingCommand(ipAddress);
                
                if (result) {
                    log.debug("IP {} ping成功（第{}次尝试）", ipAddress, attempt);
                    return true;
                } else {
                    log.debug("IP {} ping失败（第{}次尝试）", ipAddress, attempt);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("ping检测被中断：{}", e.getMessage());
                return false;
            } catch (Exception e) {
                log.warn("第{}次ping检测IP {} 失败：{}", attempt, ipAddress, e.getMessage());
            }
        }
        
        log.debug("IP {} ping失败，已尝试{}次", ipAddress, attempt - 1);
        return false;
    }

    /**
     * 执行ping命令
     * @param ipAddress IP地址
     * @return 是否ping通
     */
    private boolean executePingCommand(String ipAddress) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            
            if (isWindows) {
                processBuilder.command("ping", "-n", "1", "-w", String.valueOf(checkTimeout / 1000), ipAddress);
            } else {
                processBuilder.command("ping", "-c", "1", "-W", String.valueOf(checkTimeout / 1000), ipAddress);
            }
            
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            
            log.debug("ping {} 命令执行结果，退出码：{}", ipAddress, exitCode);
            
            return exitCode == 0;
        } catch (Exception e) {
            log.error("执行ping命令失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 更新窗口在线状态
     * @param windowId 窗口ID
     * @param onlineStatus 在线状态（0：离线，1：在线）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWindowOnlineStatus(Long windowId, Integer onlineStatus) {
        try {
            int result = windowMapper.batchUpdateOnlineStatus(windowId, onlineStatus);
            if (result > 0) {
                log.debug("更新窗口[{}]在线状态为：{}", windowId, onlineStatus == 1 ? "在线" : "离线");
            } else {
                log.warn("更新窗口[{}]在线状态失败，影响行数为0", windowId);
            }
        } catch (Exception e) {
            log.error("更新窗口[{}]在线状态失败", windowId, e);
            throw e;
        }
    }

    /**
     * 根据窗口ID检测在线状态
     * @param windowId 窗口ID
     * @return 是否在线
     */
    @Override
    public boolean checkWindowOnlineStatusById(Long windowId) {
        try {
            Window window = windowMapper.selectById(windowId);
            if (window == null) {
                log.warn("窗口[{}]不存在", windowId);
                return false;
            }

            boolean isOnline = checkWindowOnlineStatus(window);
            Integer newStatus = isOnline ? 1 : 0;

            updateWindowOnlineStatus(windowId, newStatus);

            log.info("窗口[{}]({})在线状态检测完成，状态：{}", 
                window.getWindowCode(), window.getCashierIpAddress(), 
                isOnline ? "在线" : "离线");

            return isOnline;
        } catch (Exception e) {
            log.error("检测窗口[{}]在线状态失败", windowId, e);
            return false;
        }
    }
}
