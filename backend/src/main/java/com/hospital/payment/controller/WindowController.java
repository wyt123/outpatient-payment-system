package com.hospital.payment.controller;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.common.Result;
import com.hospital.payment.dto.WindowQueryRequest;
import com.hospital.payment.dto.WindowRequest;
import com.hospital.payment.entity.Window;
import com.hospital.payment.service.WindowService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/windows")
public class WindowController {
    
    @Autowired
    private WindowService windowService;
    
    /**
     * 分页查询窗口列表
     */
    @GetMapping
    public Result<PageInfo<Window>> getWindowsByPage(@Valid WindowQueryRequest query) {
        PageInfo<Window> pageInfo = windowService.getWindowsByPage(query);
        return Result.success(pageInfo);
    }
    
    /**
     * 根据ID查询窗口详情
     */
    @GetMapping("/{id}")
    public Result<Window> getWindowById(@PathVariable Long id) {
        Window window = windowService.getWindowById(id);
        if (window == null) {
            return Result.error("窗口不存在");
        }
        return Result.success(window);
    }
    
    /**
     * 根据窗口编号查询窗口
     */
    @GetMapping("/code/{windowCode}")
    public Result<Window> getWindowByWindowCode(@PathVariable String windowCode) {
        Window window = windowService.getWindowByWindowCode(windowCode);
        if (window == null) {
            return Result.error("窗口不存在");
        }
        return Result.success(window);
    }
    
    /**
     * 根据收费窗口IP地址查询窗口
     */
    @GetMapping("/cashier-ip/{ipAddress}")
    public Result<Window> getWindowByCashierIpAddress(@PathVariable String ipAddress) {
        Window window = windowService.getWindowByCashierIpAddress(ipAddress);
        if (window == null) {
            return Result.error("窗口不存在");
        }
        return Result.success(window);
    }
    
    /**
     * 根据显示屏IP地址查询窗口
     */
    @GetMapping("/display-ip/{ipAddress}")
    public Result<Window> getWindowByDisplayIpAddress(@PathVariable String ipAddress) {
        Window window = windowService.getWindowByDisplayIpAddress(ipAddress);
        if (window == null) {
            return Result.error("窗口不存在");
        }
        return Result.success(window);
    }
    
    /**
     * 新增窗口
     */
    @PostMapping
    public Result<Long> createWindow(@Valid @RequestBody WindowRequest request) {
        try {
            String operator = getCurrentUsername();
            Long windowId = windowService.createWindow(request, operator);
            return Result.success(windowId);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新窗口信息
     */
    @PutMapping("/{id}")
    public Result<Boolean> updateWindow(@PathVariable Long id, @Valid @RequestBody WindowRequest request) {
        try {
            String operator = getCurrentUsername();
            Boolean result = windowService.updateWindow(id, request, operator);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除窗口
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteWindow(@PathVariable Long id) {
        try {
            Boolean result = windowService.deleteWindow(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取当前用户名
     */
    private String getCurrentUsername() {
        // 从Spring Security的SecurityContext中获取当前用户名
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}