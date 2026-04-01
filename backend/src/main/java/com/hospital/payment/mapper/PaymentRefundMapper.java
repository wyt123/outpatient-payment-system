package com.hospital.payment.mapper;

import com.hospital.payment.entity.PaymentRefund;
import com.hospital.payment.dto.PaymentRefundQueryRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PaymentRefundMapper {
    
    /**
     * 根据ID查询缴退费信息
     */
    PaymentRefund selectById(@Param("id") Long id);
    
    /**
     * 根据ID列表查询缴退费信息
     */
    List<PaymentRefund> selectByIds(@Param("ids") List<Long> ids);
    
    /**
     * 分页查询缴退费信息列表
     */
    List<PaymentRefund> selectByQuery(PaymentRefundQueryRequest query);
    
    /**
     * 查询缴退费信息总数
     */
    long countByQuery(PaymentRefundQueryRequest query);
    
    /**
     * 新增缴退费信息
     */
    int insert(PaymentRefund paymentRefund);
    
    /**
     * 更新缴退费信息
     */
    int updateById(PaymentRefund paymentRefund);
    
    /**
     * 删除缴退费信息
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 统计今日指定类型的记录数
     */
    Long countTodayByType(@Param("type") Integer type);
    
    /**
     * 统计今日指定类型的总金额
     */
    java.math.BigDecimal sumTodayAmountByType(@Param("type") Integer type);
    
    /**
     * 获取今日收费员业务统计
     */
    List<java.util.Map<String, Object>> getTodayCashierStatistics();
    
    /**
     * 统计指定日期和类型的记录数
     */
    Long countByDateAndType(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, @Param("type") Integer type);
    
    /**
     * 统计指定日期和类型的总金额
     */
    java.math.BigDecimal sumAmountByDateAndType(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime, @Param("type") Integer type);
    
    /**
     * 获取指定日期的收费员业务统计
     */
    List<java.util.Map<String, Object>> getCashierStatisticsByDate(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}