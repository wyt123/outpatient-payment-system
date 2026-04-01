package com.hospital.payment.service;

import com.hospital.payment.entity.Window;

/**
 * 窗口在线状态检测服务接口
 */
public interface WindowOnlineStatusService {

    /**
     * 检测所有窗口的在线状态
     */
    void checkAllWindowsOnlineStatus();

    /**
     * 更新窗口在线状态
     * @param windowId 窗口ID
     * @param onlineStatus 在线状态（0：离线，1：在线）
     */
    void updateWindowOnlineStatus(Long windowId, Integer onlineStatus);

    /**
     * 根据窗口ID检测在线状态
     * @param windowId 窗口ID
     * @return 是否在线
     */
    boolean checkWindowOnlineStatusById(Long windowId);
}
