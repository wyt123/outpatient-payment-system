package com.hospital.payment.service;

import com.hospital.payment.dto.DashboardStatisticsResponse;

/**
 * 仪表盘服务接口
 */
public interface DashboardService {
    
    /**
     * 获取今日仪表盘统计数据
     * @return 今日统计数据
     */
    DashboardStatisticsResponse getTodayStatistics();
    
    /**
     * 根据日期获取仪表盘统计数据
     * @param date 日期（格式：yyyy-MM-dd）
     * @return 指定日期的统计数据
     */
    DashboardStatisticsResponse getStatisticsByDate(String date);
}