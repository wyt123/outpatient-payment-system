package com.hospital.payment.service;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.WindowQueryRequest;
import com.hospital.payment.dto.WindowRequest;
import com.hospital.payment.entity.Window;

public interface WindowService {
    
    /**
     * 分页查询窗口列表
     */
    PageInfo<Window> getWindowsByPage(WindowQueryRequest query);
    
    /**
     * 根据ID查询窗口
     */
    Window getWindowById(Long id);
    
    /**
     * 根据窗口编号查询窗口
     */
    Window getWindowByWindowCode(String windowCode);
    
    /**
     * 根据收费窗口IP地址查询窗口
     */
    Window getWindowByCashierIpAddress(String cashierIpAddress);
    
    /**
     * 根据显示屏IP地址查询窗口
     */
    Window getWindowByDisplayIpAddress(String displayIpAddress);
    
    /**
     * 新增窗口
     */
    Long createWindow(WindowRequest request, String operator);
    
    /**
     * 更新窗口信息
     */
    Boolean updateWindow(Long id, WindowRequest request, String operator);
    
    /**
     * 删除窗口
     */
    Boolean deleteWindow(Long id);
}