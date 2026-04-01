package com.hospital.payment.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.payment.dto.ExternalApiRequest;
import com.hospital.payment.service.MessageLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

/**
 * 消息转发日志服务实现类
 * 统一管理所有消息转发相关的日志记录
 */
@Slf4j
@Service
public class MessageLogServiceImpl implements MessageLogService {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * 消息转发日志目录，从配置文件读取
     * 开发环境：logs
     * 生产环境：/var/log/payment-system
     */
    @Value("${message.log.dir:logs}")
    private String logDir;
    
    // 日志文件路径
    private static final String LOG_FILE_PREFIX = "message-forward-";
    private static final String LOG_FILE_EXTENSION = ".log";
    
    // 日期时间格式化器
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public void logForwardMessage(String cashierIpAddress, String displayIpAddress, 
                                 Integer apiType, Object request, boolean success, String errorMessage) {
        try {
            // 准备日志信息
            String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
            String requestData = "";
            
            // 将请求对象转换为JSON字符串
            if (request != null) {
                requestData = objectMapper.writeValueAsString(request);
            }
            
            // 记录到控制台
            if (success) {
                log.info("异步转发成功，显示屏IP：{}，接口类型：{}", displayIpAddress, apiType);
            } else {
                log.warn("异步转发失败，显示屏IP：{}，接口类型：{}，错误：{}", 
                        displayIpAddress, apiType, errorMessage);
            }
            
            // 记录到文件
            writeForwardLogToFile(timestamp, cashierIpAddress, displayIpAddress, 
                                apiType, requestData, success ? 1 : 0, errorMessage);
            
        } catch (Exception e) {
            log.error("记录消息转发日志失败", e);
        }
    }
    
    /**
     * 将转发日志写入文件
     */
    private void writeForwardLogToFile(String timestamp, String cashierIpAddress, String displayIpAddress, 
                                      Integer apiType, String requestData, Integer result, String errorMessage) {
        try {
            // 确保日志目录存在
            Path logDirPath = Paths.get(logDir);
            if (!Files.exists(logDirPath)) {
                Files.createDirectories(logDirPath);
            }
            
            // 构建带日期的日志文件名
            String today = LocalDate.now().format(DATE_FORMATTER);
            String logFileName = LOG_FILE_PREFIX + today + LOG_FILE_EXTENSION;
            
            // 构建日志文件路径
            Path logFilePath = logDirPath.resolve(logFileName);
            
            // 获取接口名称
            String apiName = getApiNameByType(apiType);
            
            // 构建简化版日志条目
            StringBuilder logEntry = new StringBuilder();
            
            // 基本信息行
            logEntry.append("========================================").append(System.lineSeparator());
            logEntry.append("时间: ").append(timestamp).append(System.lineSeparator());
            logEntry.append("接口: ").append(apiName).append(" (类型:").append(apiType).append(")").append(System.lineSeparator());
            logEntry.append("窗口IP: ").append(cashierIpAddress).append(System.lineSeparator());
            
            if (displayIpAddress != null) {
                logEntry.append("显示屏IP: ").append(displayIpAddress).append(System.lineSeparator());
            } else {
                logEntry.append("显示屏IP: 未找到").append(System.lineSeparator());
            }
            
            // 结果状态
            if (result == 1) {
                logEntry.append("状态: ✓ 转发成功").append(System.lineSeparator());
            } else {
                logEntry.append("状态: ✗ 转发失败").append(System.lineSeparator());
                if (errorMessage != null) {
                    logEntry.append("错误原因: ").append(errorMessage).append(System.lineSeparator());
                }
            }
            
            // 原始请求体（完整记录第三方请求）
            logEntry.append("原始请求体: ").append(requestData).append(System.lineSeparator());
            logEntry.append("========================================").append(System.lineSeparator());
            logEntry.append(System.lineSeparator());
            
            // 写入日志文件，使用UTF-8编码
            try (BufferedWriter writer = Files.newBufferedWriter(logFilePath, 
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                writer.write(logEntry.toString());
                writer.flush();
            }
            
            // 定期清理旧日志文件
            cleanOldLogFiles();
            
        } catch (IOException e) {
            log.error("写入消息转发日志文件失败", e);
        }
    }
    
    /**
     * 根据API类型获取接口名称
     */
    private String getApiNameByType(Integer apiType) {
        switch (apiType) {
            case 1:
                return "收费详情";
            case 2:
                return "支付方式明细";
            case 3:
                return "退费方式明细";
            case 4:
                return "预约记录";
            default:
                return "未知接口";
        }
    }
    
    /**
     * 清理半年前的日志文件
     */
    private void cleanOldLogFiles() {
        try {
            Path logDirPath = Paths.get(logDir);
            if (!Files.exists(logDirPath)) {
                return;
            }
            
            // 计算半年前的日期（6个月）
            LocalDate sixMonthsAgo = LocalDate.now().minus(6, ChronoUnit.MONTHS);
            
            // 获取日志目录中的所有文件
            try (Stream<Path> files = Files.list(logDirPath)) {
                files.filter(Files::isRegularFile)
                     .filter(path -> {
                         String fileName = path.getFileName().toString();
                         // 只处理以message-forward-开头且以.log结尾的文件
                         return fileName.startsWith(LOG_FILE_PREFIX) && fileName.endsWith(LOG_FILE_EXTENSION);
                     })
                     .forEach(path -> {
                         try {
                             String fileName = path.getFileName().toString();
                             // 从文件名中提取日期部分
                             String dateStr = fileName.substring(
                                 LOG_FILE_PREFIX.length(), 
                                 fileName.length() - LOG_FILE_EXTENSION.length()
                             );
                             
                             // 解析文件日期
                             LocalDate fileDate = LocalDate.parse(dateStr, DATE_FORMATTER);
                             
                             // 如果文件日期早于半年前，则删除文件
                             if (fileDate.isBefore(sixMonthsAgo)) {
                                 Files.delete(path);
                                 log.info("已删除半年前的日志文件: {}", fileName);
                             }
                         } catch (Exception e) {
                             // 如果解析失败或删除失败，记录错误但不影响其他文件处理
                             log.error("处理日志文件时出错: {}", path.getFileName(), e);
                         }
                     });
            }
        } catch (Exception e) {
            log.error("清理旧日志文件时出错", e);
        }
    }
}