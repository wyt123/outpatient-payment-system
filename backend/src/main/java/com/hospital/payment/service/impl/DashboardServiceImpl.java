package com.hospital.payment.service.impl;

import com.hospital.payment.dto.DashboardStatisticsResponse;
import com.hospital.payment.mapper.AppointmentMapper;
import com.hospital.payment.mapper.PaymentRefundMapper;
import com.hospital.payment.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现类
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private PaymentRefundMapper paymentRefundMapper;
    
    @Autowired
    private AppointmentMapper appointmentMapper;

    @Override
    public DashboardStatisticsResponse getTodayStatistics() {
        return getStatisticsByDate(null);
    }
    
    @Override
    public DashboardStatisticsResponse getStatisticsByDate(String date) {
        DashboardStatisticsResponse response = new DashboardStatisticsResponse();
        
        // 确定查询日期
        LocalDate queryDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        LocalDateTime startDateTime = LocalDateTime.of(queryDate, LocalTime.MIN);
        LocalDateTime endDateTime = LocalDateTime.of(queryDate, LocalTime.MAX);
        
        // 获取指定日期的缴费统计
        Long paymentCount = paymentRefundMapper.countByDateAndType(startDateTime, endDateTime, 2); // type=2表示缴费
        BigDecimal paymentAmount = paymentRefundMapper.sumAmountByDateAndType(startDateTime, endDateTime, 2);
        
        // 获取指日日期的退费统计
        Long refundCount = paymentRefundMapper.countByDateAndType(startDateTime, endDateTime, 3); // type=3表示退费
        BigDecimal refundAmount = paymentRefundMapper.sumAmountByDateAndType(startDateTime, endDateTime, 3);
        
        // 获取指日日期的预约检测统计
        Long appointmentCount = appointmentMapper.countAppointmentsByDate(startDateTime, endDateTime);
        
        // 获取收费员业务统计
        List<Map<String, Object>> cashierStats = paymentRefundMapper.getCashierStatisticsByDate(startDateTime, endDateTime);
        List<DashboardStatisticsResponse.CashierStatistics> cashierStatistics = new ArrayList<>();
        
        for (Map<String, Object> stat : cashierStats) {
            DashboardStatisticsResponse.CashierStatistics cashier = new DashboardStatisticsResponse.CashierStatistics();
            cashier.setCashierCode((String) stat.get("cashierCode"));
            cashier.setPaymentCount(((Number) stat.get("paymentCount")).longValue());
            cashier.setPaymentAmount((BigDecimal) stat.get("paymentAmount"));
            cashier.setRefundCount(((Number) stat.get("refundCount")).longValue());
            cashier.setRefundAmount((BigDecimal) stat.get("refundAmount"));
            cashier.setAppointmentCount(((Number) stat.get("appointmentCount")).longValue());
            cashier.setTotalBusinessCount(((Number) stat.get("totalBusinessCount")).longValue());
            cashierStatistics.add(cashier);
        }
        
        // 设置响应数据
        response.setTodayPaymentCount(paymentCount);
        response.setTodayPaymentAmount(paymentAmount);
        response.setTodayRefundCount(refundCount);
        response.setTodayRefundAmount(refundAmount);
        response.setTodayAppointmentCount(appointmentCount);
        response.setCashierStatistics(cashierStatistics);
        
        return response;
    }
}