package com.hospital.payment.mapper;

import com.hospital.payment.entity.Appointment;
import com.hospital.payment.dto.AppointmentQueryRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
@Repository
public interface AppointmentMapper {
    
    List<Appointment> selectByPage(AppointmentQueryRequest query);
    
    long selectCount(AppointmentQueryRequest query);
    
    Appointment selectById(@Param("id") Long id);
    
    List<Appointment> selectByIds(@Param("ids") List<Long> ids);
    
    int insert(Appointment appointment);
    
    /**
     * 统计今日预约检测数量
     */
    Long countTodayAppointments();
    
    /**
     * 统计指定日期的预约检测数量
     */
    Long countAppointmentsByDate(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}