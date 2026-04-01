package com.hospital.payment.controller;

import com.hospital.payment.common.Result;
import com.hospital.payment.dto.DashboardStatisticsResponse;
import com.hospital.payment.service.DashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘控制器
 * 提供仪表盘统计数据接口
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    /**
     * 获取仪表盘统计数据
     * @param date 日期（格式：yyyy-MM-dd），不传则查询今日数据
     * @return 仪表盘统计数据
     */
    @GetMapping
    public Result<DashboardStatisticsResponse> getStatistics(@RequestParam(required = false) String date) {
        try {
            DashboardStatisticsResponse statistics;
            if (date != null && !date.isEmpty()) {
                // 查询指定日期的数据
                statistics = dashboardService.getStatisticsByDate(date);
            } else {
                // 查询今日数据
                statistics = dashboardService.getTodayStatistics();
            }
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }
}