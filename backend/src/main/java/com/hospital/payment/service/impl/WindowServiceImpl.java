package com.hospital.payment.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.WindowQueryRequest;
import com.hospital.payment.dto.WindowRequest;
import com.hospital.payment.entity.Window;
import com.hospital.payment.mapper.WindowMapper;
import com.hospital.payment.service.WindowService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WindowServiceImpl implements WindowService {
    
    @Autowired
    private WindowMapper windowMapper;
    
    @Override
    public PageInfo<Window> getWindowsByPage(WindowQueryRequest query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<Window> windows = windowMapper.selectByQuery(query);
        return new PageInfo<>(windows);
    }
    
    @Override
    public Window getWindowById(Long id) {
        return windowMapper.selectById(id);
    }
    
    @Override
    public Window getWindowByWindowCode(String windowCode) {
        return windowMapper.selectByWindowCode(windowCode);
    }
    
    @Override
    public Window getWindowByCashierIpAddress(String cashierIpAddress) {
        return windowMapper.selectByCashierIpAddress(cashierIpAddress);
    }
    
    @Override
    public Window getWindowByDisplayIpAddress(String displayIpAddress) {
        return windowMapper.selectByDisplayIpAddress(displayIpAddress);
    }
    
    @Override
    @Transactional
    public Long createWindow(WindowRequest request, String operator) {
        // 检查窗口编号是否已存在
        Window existingWindow = windowMapper.selectByWindowCode(request.getWindowCode());
        if (existingWindow != null) {
            throw new RuntimeException("窗口编号已存在");
        }
        
        // 检查收费窗口IP地址是否已存在
        Window existingCashierIp = windowMapper.selectByCashierIpAddress(request.getCashierIpAddress());
        if (existingCashierIp != null) {
            throw new RuntimeException("收费窗口IP地址已存在");
        }
        
        // 检查显示屏IP地址是否已存在
        Window existingDisplayIp = windowMapper.selectByDisplayIpAddress(request.getDisplayIpAddress());
        if (existingDisplayIp != null) {
            throw new RuntimeException("显示屏IP地址已存在");
        }
        
        Window window = new Window();
        BeanUtils.copyProperties(request, window);
        window.setOnlineStatus(0); // 默认设置为离线状态
        window.setCreateBy(operator);
        window.setUpdateBy(operator);
        window.setCreateTime(LocalDateTime.now());
        window.setUpdateTime(LocalDateTime.now());
        
        windowMapper.insert(window);
        return window.getId();
    }
    
    @Override
    @Transactional
    public Boolean updateWindow(Long id, WindowRequest request, String operator) {
        Window existingWindow = windowMapper.selectById(id);
        if (existingWindow == null) {
            throw new RuntimeException("窗口不存在");
        }
        
        // 检查窗口编号是否已被其他窗口使用
        Window windowByCode = windowMapper.selectByWindowCode(request.getWindowCode());
        if (windowByCode != null && !windowByCode.getId().equals(id)) {
            throw new RuntimeException("窗口编号已被其他窗口使用");
        }
        
        // 检查收费窗口IP地址是否已被其他窗口使用
        Window windowByCashierIp = windowMapper.selectByCashierIpAddress(request.getCashierIpAddress());
        if (windowByCashierIp != null && !windowByCashierIp.getId().equals(id)) {
            throw new RuntimeException("收费窗口IP地址已被其他窗口使用");
        }
        
        // 检查显示屏IP地址是否已被其他窗口使用
        Window windowByDisplayIp = windowMapper.selectByDisplayIpAddress(request.getDisplayIpAddress());
        if (windowByDisplayIp != null && !windowByDisplayIp.getId().equals(id)) {
            throw new RuntimeException("显示屏IP地址已被其他窗口使用");
        }
        
        Window window = new Window();
        BeanUtils.copyProperties(request, window);
        window.setId(id);
        // 不更新onlineStatus字段，保持原有状态
        window.setOnlineStatus(existingWindow.getOnlineStatus());
        window.setUpdateBy(operator);
        window.setUpdateTime(LocalDateTime.now());
        
        return windowMapper.updateById(window) > 0;
    }
    
    @Override
    @Transactional
    public Boolean deleteWindow(Long id) {
        Window existingWindow = windowMapper.selectById(id);
        if (existingWindow == null) {
            throw new RuntimeException("窗口不存在");
        }
        
        return windowMapper.deleteById(id) > 0;
    }
}