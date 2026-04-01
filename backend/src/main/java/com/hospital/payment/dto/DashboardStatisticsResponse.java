package com.hospital.payment.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计数据响应DTO
 */
@Data
public class DashboardStatisticsResponse {
    
    /**
     * 今日缴费笔数
     */
    private Long todayPaymentCount;
    
    /**
     * 今日缴费总金额
     */
    private BigDecimal todayPaymentAmount;
    
    /**
     * 今日退费笔数
     */
    private Long todayRefundCount;
    
    /**
     * 今日退费总金额
     */
    private BigDecimal todayRefundAmount;
    
    /**
     * 今日预约检测笔数
     */
    private Long todayAppointmentCount;
    
    /**
     * 收费员今日业务量统计
     */
    private List<CashierStatistics> cashierStatistics;
    
    /**
     * 收费员统计数据内部类
     */
    @Data
    public static class CashierStatistics {
        /**
         * 收费员编码
         */
        private String cashierCode;
        
        /**
         * 收费员姓名（如果有）
         */
        private String cashierName;
        
        /**
         * 今日缴费笔数
         */
        private Long paymentCount;
        
        /**
         * 今日缴费总金额
         */
        private BigDecimal paymentAmount;
        
        /**
         * 今日退费笔数
         */
        private Long refundCount;
        
        /**
         * 今日退费总金额
         */
        private BigDecimal refundAmount;
        
        /**
         * 今日预约检测笔数
         */
        private Long appointmentCount;
        
        /**
         * 今日总业务量（缴费+退费+预约）
         */
        private Long totalBusinessCount;
    }
}