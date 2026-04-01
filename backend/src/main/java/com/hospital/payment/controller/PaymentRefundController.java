package com.hospital.payment.controller;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.common.Result;
import com.hospital.payment.dto.PaymentRefundQueryRequest;
import com.hospital.payment.entity.PaymentRefund;
import com.hospital.payment.service.PaymentRefundService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/payment-refund")
public class PaymentRefundController {
    
    @Autowired
    private PaymentRefundService paymentRefundService;
    
    /**
     * 分页查询缴退费信息列表
     */
    @GetMapping
    public Result<PageInfo<PaymentRefund>> getPaymentRefundByPage(@RequestParam(required = false) String startTime,
                                                                  @RequestParam(required = false) String endTime,
                                                                  @RequestParam(required = false) String windowCode,
                                                                  @RequestParam(required = false) String cashierCode,
                                                                  @RequestParam(required = false) String patientName,
                                                                  @RequestParam(required = false) Integer type,
                                                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                                                  @RequestParam(defaultValue = "20") Integer pageSize) {
        // 创建查询请求对象
        PaymentRefundQueryRequest query = new PaymentRefundQueryRequest();
        
        // 手动处理日期转换
        if (startTime != null && !startTime.isEmpty()) {
            try {
                query.setStartTime(LocalDateTime.parse(startTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                return Result.error("开始时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
        }
        
        if (endTime != null && !endTime.isEmpty()) {
            try {
                query.setEndTime(LocalDateTime.parse(endTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                return Result.error("结束时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
        }
        
        // 设置其他参数
        query.setWindowCode(windowCode);
        query.setCashierCode(cashierCode);
        query.setPatientName(patientName);
        query.setType(type);
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        
        PageInfo<PaymentRefund> pageInfo = paymentRefundService.getPaymentRefundByPage(query);
        return Result.success(pageInfo);
    }
    
    /**
     * 根据ID查询缴退费信息详情
     */
    @GetMapping("/{id}")
    public Result<PaymentRefund> getPaymentRefundById(@PathVariable Long id) {
        PaymentRefund paymentRefund = paymentRefundService.getPaymentRefundById(id);
        if (paymentRefund == null) {
            return Result.error("缴退费信息不存在");
        }
        return Result.success(paymentRefund);
    }
    
    /**
     * 导出缴退费信息为Excel
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportToExcel(@RequestParam(required = false) String startTime,
                                               @RequestParam(required = false) String endTime,
                                               @RequestParam(required = false) String windowCode,
                                               @RequestParam(required = false) String cashierCode,
                                               @RequestParam(required = false) String patientName,
                                               @RequestParam(required = false) Integer type,
                                               @RequestParam(required = false) List<Long> ids) {
        try {
            // 创建查询请求对象
            PaymentRefundQueryRequest query = new PaymentRefundQueryRequest();
            
            // 手动处理日期转换
            if (startTime != null && !startTime.isEmpty()) {
                try {
                    query.setStartTime(LocalDateTime.parse(startTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                } catch (Exception e) {
                    // 如果日期格式不正确，忽略日期参数
                    System.out.println("导出时忽略无效的开始时间: " + startTime);
                }
            }
            
            if (endTime != null && !endTime.isEmpty()) {
                try {
                    query.setEndTime(LocalDateTime.parse(endTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                } catch (Exception e) {
                    // 如果日期格式不正确，忽略日期参数
                    System.out.println("导出时忽略无效的结束时间: " + endTime);
                }
            }
            
            // 设置其他参数
            query.setWindowCode(windowCode);
            query.setCashierCode(cashierCode);
            query.setPatientName(patientName);
            query.setType(type);
            query.setIds(ids);
            
            byte[] excelData = paymentRefundService.exportToExcel(query);
            
            if (excelData == null || excelData.length == 0) {
                return ResponseEntity.noContent().build();
            }
            
            // 生成文件名
            String fileName = "缴退费信息_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()));
            headers.setContentLength(excelData.length);
            
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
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