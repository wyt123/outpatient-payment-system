package com.hospital.payment.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.PaymentRefundQueryRequest;
import com.hospital.payment.entity.PaymentRefund;
import com.hospital.payment.mapper.PaymentRefundMapper;
import com.hospital.payment.service.PaymentRefundService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class PaymentRefundServiceImpl implements PaymentRefundService {
    
    @Autowired
    private PaymentRefundMapper paymentRefundMapper;
    
    @Override
    public PageInfo<PaymentRefund> getPaymentRefundByPage(PaymentRefundQueryRequest query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<PaymentRefund> list = paymentRefundMapper.selectByQuery(query);
        return new PageInfo<>(list);
    }
    
    @Override
    public PaymentRefund getPaymentRefundById(Long id) {
        return paymentRefundMapper.selectById(id);
    }
    
    @Override
    public byte[] exportToExcel(PaymentRefundQueryRequest query) {
        List<PaymentRefund> list;
        
        // 如果提供了ID列表，则根据ID列表查询
        if (query.getIds() != null && !query.getIds().isEmpty()) {
            list = paymentRefundMapper.selectByIds(query.getIds());
        } else {
            // 否则按查询条件查询，不分页
            query.setPageNum(null);
            query.setPageSize(null);
            list = paymentRefundMapper.selectByQuery(query);
        }
        
        // 使用Apache POI生成Excel文件
        return generateExcelFile(list);
    }
    
    /**
     * 生成Excel文件
     */
    private byte[] generateExcelFile(List<PaymentRefund> list) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            // 创建工作表
            Sheet sheet = workbook.createSheet("缴退费信息");
            
            // 创建标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建数据行样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"收费员编号", "患者姓名", "窗口编号", "类型", "总金额(元)", "创建时间", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 填充数据行
            for (int i = 0; i < list.size(); i++) {
                Row row = sheet.createRow(i + 1);
                PaymentRefund item = list.get(i);
                
                // 收费员编号
                row.createCell(0).setCellValue(item.getCashierCode());
                
                // 患者姓名
                row.createCell(1).setCellValue(item.getPatientName());
                
                // 窗口编号
                row.createCell(2).setCellValue(item.getWindowCode());
                
                // 类型
                String typeText = getTypeText(item.getType());
                row.createCell(3).setCellValue(typeText);
                
                // 总金额（单位：元）
                row.createCell(4).setCellValue(item.getTotalAmount());
                
                // 创建时间
                row.createCell(5).setCellValue(item.getCreateTime().toString());
                
                // 备注
                row.createCell(6).setCellValue(item.getRemark() != null ? item.getRemark() : "");
                
                // 设置行样式
                for (int j = 0; j < headers.length; j++) {
                    row.getCell(j).setCellStyle(dataStyle);
                }
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // 设置最小列宽
                if (sheet.getColumnWidth(i) < 2000) {
                    sheet.setColumnWidth(i, 2000);
                }
                // 设置最大列宽
                if (sheet.getColumnWidth(i) > 8000) {
                    sheet.setColumnWidth(i, 8000);
                }
            }
            
            // 写入输出流
            workbook.write(out);
            return out.toByteArray();
            
        } catch (IOException e) {
            throw new RuntimeException("生成Excel文件失败", e);
        }
    }
    
    /**
     * 获取类型文本
     */
    private String getTypeText(Integer type) {
        switch (type) {
            case 1:
                return "收费详情";
            case 2:
                return "支付方式明细";
            case 3:
                return "退费信息明细";
            default:
                return "未知";
        }
    }
    
    @Override
    public PaymentRefund create(PaymentRefund paymentRefund) {
        paymentRefundMapper.insert(paymentRefund);
        return paymentRefund;
    }
}