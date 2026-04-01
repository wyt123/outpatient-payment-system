package com.hospital.payment.controller;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.common.Result;
import com.hospital.payment.dto.AppointmentQueryRequest;
import com.hospital.payment.entity.Appointment;
import com.hospital.payment.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    /**
     * 分页查询预约信息列表
     */
    @GetMapping
    public Result<PageInfo<Appointment>> getAppointmentByPage(@RequestParam(required = false) String startTime,
                                                              @RequestParam(required = false) String endTime,
                                                              @RequestParam(required = false) String windowCode,
                                                              @RequestParam(required = false) String cashierCode,
                                                              @RequestParam(required = false) String patientName,
                                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                                              @RequestParam(defaultValue = "20") Integer pageSize,
                                                              @RequestParam(defaultValue = "appointment_time") String orderBy,
                                                              @RequestParam(defaultValue = "desc") String orderDirection) {
        // 创建查询请求对象
        AppointmentQueryRequest query = new AppointmentQueryRequest();
        
        // 手动处理日期转换
        if (startTime != null && !startTime.isEmpty()) {
            try {
                query.setStartTime(java.time.LocalDateTime.parse(startTime, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                return Result.error("开始时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
        }
        
        if (endTime != null && !endTime.isEmpty()) {
            try {
                query.setEndTime(java.time.LocalDateTime.parse(endTime, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                return Result.error("结束时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
        }
        
        // 设置其他参数
        query.setWindowCode(windowCode);
        query.setCashierCode(cashierCode);
        query.setPatientName(patientName);
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setOrderBy(orderBy);
        query.setOrderDirection(orderDirection);
        
        PageInfo<Appointment> pageInfo = appointmentService.getAppointmentByPage(query);
        return Result.success(pageInfo);
    }

    /**
     * 根据ID查询预约信息
     */
    @GetMapping("/{id}")
    public Result<Appointment> getAppointmentById(@PathVariable Long id) {
        Appointment appointment = appointmentService.getAppointmentById(id);
        if (appointment == null) {
            return Result.error("预约信息不存在");
        }
        return Result.success(appointment);
    }

    /**
     * 导出预约信息到Excel
     */
    @PostMapping("/export")
    public void exportAppointments(@RequestParam(required = false) String ids, HttpServletResponse response) {
        try {
            List<Long> idList = null;
            if (ids != null && !ids.isEmpty()) {
                idList = Arrays.stream(ids.split(","))
                        .map(String::trim)
                        .map(Long::parseLong)
                        .collect(Collectors.toList());
            }
            
            appointmentService.exportAppointments(idList, response);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try {
                response.getWriter().write("导出失败: " + e.getMessage());
            } catch (Exception ex) {
                // 忽略写入异常
            }
        }
    }
}