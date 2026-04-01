package com.hospital.payment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.payment.common.Result;
import com.hospital.payment.dto.ExternalApiRequest;
import com.hospital.payment.entity.Appointment;
import com.hospital.payment.entity.PaymentRefund;
import com.hospital.payment.entity.Window;
import com.hospital.payment.mapper.WindowMapper;
import com.hospital.payment.service.AppointmentService;
import com.hospital.payment.service.MessageForwardService;
import com.hospital.payment.service.MessageQueueService;
import com.hospital.payment.service.PaymentRefundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;

/**
 * 外部API接口控制器
 * 提供标准化接口供第三方系统对接使用
 */
@Slf4j
@RestController
@RequestMapping("/external")
@Validated
public class ExternalApiController {
    
    @Autowired
    private PaymentRefundService paymentRefundService;
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private MessageForwardService messageForwardService;
    
    @Autowired
    private MessageQueueService messageQueueService;
    
    @Autowired
    private WindowMapper windowMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * 根据窗口IP获取窗口编码
     * 如果找不到则返回"DEFAULT"
     */
    private String getWindowCodeByIp(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            return "DEFAULT";
        }
        
        try {
            Window window = windowMapper.selectByCashierIpAddress(ipAddress);
            if (window != null && window.getWindowCode() != null && !window.getWindowCode().trim().isEmpty()) {
                return window.getWindowCode();
            }
        } catch (Exception e) {
            log.warn("根据窗口IP查询窗口编码失败: {}", ipAddress, e);
        }
        
        return "DEFAULT";
    }
    
    /**
     * 创建收费详情记录
     * 对应payment_refund表中类型为1的记录
     */
    @PostMapping("/payment-detail")
    public Result<PaymentRefund> createPaymentDetail(
            @Valid @RequestBody ExternalApiRequest request) {
        try {
            // 验证detail_info格式
            ExternalApiRequest.PaymentDetail paymentDetail = objectMapper.readValue(
                request.getDetailInfo(), ExternalApiRequest.PaymentDetail.class);
            
            // 查询显示屏IP
            String displayIpAddress = messageForwardService.getDisplayIpAddress(request.getCashierIpAddress());
            
            // 创建PaymentRefund对象
            PaymentRefund paymentRefund = new PaymentRefund();
            paymentRefund.setCashierCode(request.getCashierCode());
            paymentRefund.setPatientName(request.getPatientName());
            paymentRefund.setTotalAmount(request.getTotalAmount());
            paymentRefund.setWindowCode(getWindowCodeByIp(request.getCashierIpAddress())); // 根据IP获取窗口编码
            
            // 保持detailInfo数据完整，不修改原始数据
            paymentRefund.setDetailInfo(request.getDetailInfo());
            
            paymentRefund.setType(1); // 收费详情
            paymentRefund.setCashierIpAddress(request.getCashierIpAddress());
            paymentRefund.setDisplayIpAddress(displayIpAddress);
            paymentRefund.setCreateTime(LocalDateTime.now());
            paymentRefund.setCreateBy(request.getCashierCode());
            
            // 保存记录
            PaymentRefund savedRecord = paymentRefundService.create(paymentRefund);
            
            // 只有找到显示屏IP时才将消息加入队列
            if (displayIpAddress != null) {
                // 将消息加入队列，异步转发到显示屏
                messageQueueService.enqueueMessage(request, 1);
            } else {
                // 记录警告日志，不加入队列
                log.warn("========================================");
                log.warn("目标显示屏IP不存在");
                log.warn("窗口IP: {}", request.getCashierIpAddress());
                log.warn("接口类型: 收费详情 (类型:1)");
                log.warn("已终止转发流程，不加入队列");
                log.warn("========================================");
            }
            
            return Result.success(savedRecord);
        } catch (Exception e) {
            log.error("创建收费详情记录失败", e);
            return Result.error("创建收费详情记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建支付方式明细记录
     * 对应payment_refund表中类型为2的记录
     */
    @PostMapping("/payment-method")
    public Result<PaymentRefund> createPaymentMethod(
            @Valid @RequestBody ExternalApiRequest request) {
        try {
            // 验证detail_info格式
            ExternalApiRequest.PaymentMethodInfo paymentMethodInfo = objectMapper.readValue(
                request.getDetailInfo(), ExternalApiRequest.PaymentMethodInfo.class);
            
            // 查询显示屏IP
            String displayIpAddress = messageForwardService.getDisplayIpAddress(request.getCashierIpAddress());
            
            // 创建PaymentRefund对象
            PaymentRefund paymentRefund = new PaymentRefund();
            paymentRefund.setCashierCode(request.getCashierCode());
            paymentRefund.setPatientName(request.getPatientName());
            paymentRefund.setTotalAmount(request.getTotalAmount());
            paymentRefund.setWindowCode(getWindowCodeByIp(request.getCashierIpAddress())); // 根据IP获取窗口编码
            
            // 保持detailInfo数据完整，不修改原始数据
            paymentRefund.setDetailInfo(request.getDetailInfo());
            
            paymentRefund.setType(2); // 支付方式明细
            paymentRefund.setCashierIpAddress(request.getCashierIpAddress());
            paymentRefund.setDisplayIpAddress(displayIpAddress);
            paymentRefund.setCreateTime(LocalDateTime.now());
            paymentRefund.setCreateBy(request.getCashierCode());
            
            // 保存记录
            PaymentRefund savedRecord = paymentRefundService.create(paymentRefund);
            
            // 只有找到显示屏IP时才将消息加入队列
            if (displayIpAddress != null) {
                // 将消息加入队列，异步转发到显示屏
                messageQueueService.enqueueMessage(request, 2);
            } else {
                // 记录警告日志，不加入队列
                log.warn("========================================");
                log.warn("目标显示屏IP不存在");
                log.warn("窗口IP: {}", request.getCashierIpAddress());
                log.warn("接口类型: 支付方式明细 (类型:2)");
                log.warn("已终止转发流程，不加入队列");
                log.warn("========================================");
            }
            
            return Result.success(savedRecord);
        } catch (Exception e) {
            log.error("创建支付方式明细记录失败", e);
            return Result.error("创建支付方式明细记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建退费方式明细记录
     * 对应payment_refund表中类型为3的记录
     */
    @PostMapping("/refund-detail")
    public Result<PaymentRefund> createRefundDetail(
            @Valid @RequestBody ExternalApiRequest request) {
        try {
            // 验证detail_info格式
            ExternalApiRequest.PaymentMethodInfo refundMethodInfo = objectMapper.readValue(
                request.getDetailInfo(), ExternalApiRequest.PaymentMethodInfo.class);
            
            // 查询显示屏IP
            String displayIpAddress = messageForwardService.getDisplayIpAddress(request.getCashierIpAddress());
            
            // 创建PaymentRefund对象
            PaymentRefund paymentRefund = new PaymentRefund();
            paymentRefund.setCashierCode(request.getCashierCode());
            paymentRefund.setPatientName(request.getPatientName());
            paymentRefund.setTotalAmount(request.getTotalAmount());
            paymentRefund.setWindowCode(getWindowCodeByIp(request.getCashierIpAddress())); // 根据IP获取窗口编码
            
            // 保持detailInfo数据完整，不修改原始数据
            paymentRefund.setDetailInfo(request.getDetailInfo());
            
            paymentRefund.setType(3); // 退费方式明细
            paymentRefund.setCashierIpAddress(request.getCashierIpAddress());
            paymentRefund.setDisplayIpAddress(displayIpAddress);
            paymentRefund.setCreateTime(LocalDateTime.now());
            paymentRefund.setCreateBy(request.getCashierCode());
            
            // 保存记录
            PaymentRefund savedRecord = paymentRefundService.create(paymentRefund);
            
            // 只有找到显示屏IP时才将消息加入队列
            if (displayIpAddress != null) {
                // 将消息加入队列，异步转发到显示屏
                messageQueueService.enqueueMessage(request, 3);
            } else {
                // 记录警告日志，不加入队列
                log.warn("========================================");
                log.warn("目标显示屏IP不存在");
                log.warn("窗口IP: {}", request.getCashierIpAddress());
                log.warn("接口类型: 退费方式明细 (类型:3)");
                log.warn("已终止转发流程，不加入队列");
                log.warn("========================================");
            }
            
            return Result.success(savedRecord);
        } catch (Exception e) {
            log.error("创建退费方式明细记录失败", e);
            return Result.error("创建退费方式明细记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建预约记录
     * 对应appointment表中的记录
     */
    @PostMapping("/appointment")
    public Result<Appointment> createAppointment(
            @Valid @RequestBody ExternalApiRequest request) {
        try {
            // 查询显示屏IP
            String displayIpAddress = messageForwardService.getDisplayIpAddress(request.getCashierIpAddress());
            
            // 创建Appointment对象
            Appointment appointment = new Appointment();
            appointment.setCashierCode(request.getCashierCode());
            appointment.setPatientName(request.getPatientName());
            appointment.setWindowCode(getWindowCodeByIp(request.getCashierIpAddress())); // 根据IP获取窗口编码
            
            // 保持detailInfo数据完整，不修改原始数据
            appointment.setDetailInfo(request.getDetailInfo());
            
            appointment.setCashierIpAddress(request.getCashierIpAddress());
            appointment.setDisplayIpAddress(displayIpAddress);
            appointment.setCreateTime(LocalDateTime.now());
            appointment.setCreateBy(request.getCashierCode());
            
            // 尝试从detailInfo中解析预约时间，如果失败则使用当前时间
            try {
                com.fasterxml.jackson.databind.JsonNode jsonNode = objectMapper.readTree(request.getDetailInfo());
                if (jsonNode.has("AppointmentTime")) {
                    String appointmentTimeStr = jsonNode.get("AppointmentTime").asText();
                    appointment.setAppointmentTime(LocalDateTime.parse(appointmentTimeStr, 
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                } else {
                    appointment.setAppointmentTime(LocalDateTime.now());
                }
            } catch (Exception e) {
                appointment.setAppointmentTime(LocalDateTime.now());
            }
            
            // 保存记录
            Appointment savedRecord = appointmentService.create(appointment);
            
            // 只有找到显示屏IP时才将消息加入队列
            if (displayIpAddress != null) {
                // 将消息加入队列，异步转发到显示屏
                messageQueueService.enqueueMessage(request, 4);
            } else {
                // 记录警告日志，不加入队列
                log.warn("========================================");
                log.warn("目标显示屏IP不存在");
                log.warn("窗口IP: {}", request.getCashierIpAddress());
                log.warn("接口类型: 预约记录 (类型:4)");
                log.warn("已终止转发流程，不加入队列");
                log.warn("========================================");
            }
            
            return Result.success(savedRecord);
        } catch (Exception e) {
            log.error("创建预约记录失败", e);
            return Result.error("创建预约记录失败：" + e.getMessage());
        }
    }
}