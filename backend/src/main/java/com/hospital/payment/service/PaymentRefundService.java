package com.hospital.payment.service;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.PaymentRefundQueryRequest;
import com.hospital.payment.entity.PaymentRefund;

public interface PaymentRefundService {
    
    /**
     * 分页查询缴退费信息列表
     */
    PageInfo<PaymentRefund> getPaymentRefundByPage(PaymentRefundQueryRequest query);
    
    /**
     * 根据ID查询缴退费信息
     */
    PaymentRefund getPaymentRefundById(Long id);
    
    /**
     * 导出缴退费信息为Excel
     */
    byte[] exportToExcel(PaymentRefundQueryRequest query);
    
    /**
     * 创建缴退费记录
     */
    PaymentRefund create(PaymentRefund paymentRefund);
}