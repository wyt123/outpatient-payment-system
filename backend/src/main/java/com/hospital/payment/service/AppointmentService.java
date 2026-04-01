package com.hospital.payment.service;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.AppointmentQueryRequest;
import com.hospital.payment.entity.Appointment;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

public interface AppointmentService {
    
    PageInfo<Appointment> getAppointmentByPage(AppointmentQueryRequest query);
    
    Appointment getAppointmentById(Long id);
    
    List<Appointment> getAppointmentByIds(List<Long> ids);
    
    void exportAppointments(List<Long> ids, HttpServletResponse response);
    
    /**
     * 创建预约记录
     */
    Appointment create(Appointment appointment);
}