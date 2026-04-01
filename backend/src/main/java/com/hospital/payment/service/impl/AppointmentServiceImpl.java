package com.hospital.payment.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.AppointmentQueryRequest;
import com.hospital.payment.entity.Appointment;
import com.hospital.payment.mapper.AppointmentMapper;
import com.hospital.payment.service.AppointmentService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Override
    public PageInfo<Appointment> getAppointmentByPage(AppointmentQueryRequest query) {
        // 使用PageHelper进行分页
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        
        // 查询数据
        List<Appointment> list = appointmentMapper.selectByPage(query);
        
        // 创建PageInfo对象
        PageInfo<Appointment> pageInfo = new PageInfo<>(list);
        
        return pageInfo;
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentMapper.selectById(id);
    }

    @Override
    public List<Appointment> getAppointmentByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return appointmentMapper.selectByIds(ids);
    }

    @Override
    public void exportAppointments(List<Long> ids, HttpServletResponse response) {
        try {
            // 获取数据
            List<Appointment> appointments;
            if (CollectionUtils.isEmpty(ids)) {
                // 如果没有指定ID，导出所有数据
                AppointmentQueryRequest query = new AppointmentQueryRequest();
                query.setPageNum(1);
                query.setPageSize(10000); // 设置一个较大的值
                appointments = appointmentMapper.selectByPage(query);
            } else {
                appointments = appointmentMapper.selectByIds(ids);
            }

            if (CollectionUtils.isEmpty(appointments)) {
                throw new RuntimeException("没有可导出的数据");
            }

            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("预约信息");

            // 创建标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // 创建数据行样式
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.LEFT);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataStyle.setWrapText(true);

            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "收费员编号", "患者姓名", "窗口编号", "预约时间", "预约详情", "创建时间", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < appointments.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Appointment appointment = appointments.get(i);

                // ID
                row.createCell(0).setCellValue(appointment.getId() != null ? appointment.getId() : 0);

                // 收费员编号
                row.createCell(1).setCellValue(appointment.getCashierCode() != null ? appointment.getCashierCode() : "");

                // 患者姓名
                row.createCell(2).setCellValue(appointment.getPatientName() != null ? appointment.getPatientName() : "");

                // 窗口编号
                row.createCell(3).setCellValue(appointment.getWindowCode() != null ? appointment.getWindowCode() : "");

                // 预约时间
                if (appointment.getAppointmentTime() != null) {
                    row.createCell(4).setCellValue(appointment.getAppointmentTime().format(formatter));
                } else {
                    row.createCell(4).setCellValue("");
                }

                // 预约详情
                String detailInfo = formatDetailInfo(appointment.getDetailInfo());
                Cell detailCell = row.createCell(5);
                detailCell.setCellValue(detailInfo);
                detailCell.setCellStyle(dataStyle);

                // 创建时间
                if (appointment.getCreateTime() != null) {
                    row.createCell(6).setCellValue(appointment.getCreateTime().format(formatter));
                } else {
                    row.createCell(6).setCellValue("");
                }

                // 备注
                row.createCell(7).setCellValue(appointment.getRemark() != null ? appointment.getRemark() : "");
            }

            // 设置列宽
            sheet.setColumnWidth(0, 3000);  // ID
            sheet.setColumnWidth(1, 4000);  // 收费员编号
            sheet.setColumnWidth(2, 5000);  // 患者姓名
            sheet.setColumnWidth(3, 4000);  // 窗口编号
            sheet.setColumnWidth(4, 6000);  // 预约时间
            sheet.setColumnWidth(5, 15000); // 预约详情
            sheet.setColumnWidth(6, 6000);  // 创建时间
            sheet.setColumnWidth(7, 8000);  // 备注

            // 设置响应头
            String fileName = "预约信息_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()));

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
                outputStream.flush();
            }

            workbook.close();
        } catch (IOException e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    private String formatDetailInfo(String detailInfo) {
        if (!StringUtils.hasText(detailInfo)) {
            return "";
        }

        try {
            // 尝试解析JSON格式的详情信息
            StringBuilder sb = new StringBuilder();
            
            // 简单的JSON解析，提取检测项目信息
            if (detailInfo.contains("\"tests\"")) {
                // 提取检测项目
                String testsPart = detailInfo.substring(detailInfo.indexOf("\"tests\":[") + 9, 
                                                         detailInfo.indexOf("]", detailInfo.indexOf("\"tests\":[") + 9));
                
                // 分割每个检测项
                String[] testItems = testsPart.split("\\},\\{");
                for (int i = 0; i < testItems.length; i++) {
                    String item = testItems[i];
                    // 清理JSON符号
                    item = item.replaceAll("[\\{\\}\"]", "");
                    
                    // 提取检测项目名称
                    if (item.contains("name:")) {
                        String name = item.substring(item.indexOf("name:") + 5, 
                                                   item.indexOf(",", item.indexOf("name:") + 5));
                        sb.append("检测项目: ").append(name.trim()).append("\n");
                    }
                    
                    // 提取规格
                    if (item.contains("specification:")) {
                        String spec = item.substring(item.indexOf("specification:") + 13, 
                                                    item.indexOf(",", item.indexOf("specification:") + 13));
                        sb.append("规格: ").append(spec.trim()).append("\n");
                    }
                    
                    // 提取价格
                    if (item.contains("price:")) {
                        String price = item.substring(item.indexOf("price:") + 6, 
                                                    item.indexOf(",", item.indexOf("price:") + 6));
                        sb.append("价格: ").append(Double.parseDouble(price.trim())).append("元\n");
                    }
                    
                    // 提取数量
                    if (item.contains("quantity:")) {
                        String quantity = item.substring(item.indexOf("quantity:") + 9, 
                                                       item.indexOf(",", item.indexOf("quantity:") + 9));
                        sb.append("数量: ").append(quantity.trim()).append("\n");
                    }
                    
                    // 提取金额
                    if (item.contains("amount:")) {
                        String amount = item.substring(item.indexOf("amount:") + 7, 
                                                     item.indexOf(",", item.indexOf("amount:") + 7));
                        sb.append("金额: ").append(Double.parseDouble(amount.trim())).append("元\n");
                    }
                    
                    if (i < testItems.length - 1) {
                        sb.append("-----------------\n");
                    }
                }
            } else {
                // 如果不是预期的格式，直接返回原始字符串
                return detailInfo;
            }
            
            return sb.toString();
        } catch (Exception e) {
            // 解析失败时返回原始字符串
            return detailInfo;
        }
    }
    
    @Override
    public Appointment create(Appointment appointment) {
        appointmentMapper.insert(appointment);
        return appointment;
    }
}