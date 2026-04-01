package com.hospital.payment.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * 日志清理配置类
 * 负责清理过期的日志文件
 */
@Slf4j
@Component
public class LogCleanupConfig {

    @Value("${logging.file.path:/app/logs}")
    private String logPath;

    @Value("${logging.file.max-history-days:30}")
    private int maxHistoryDays;

    @Value("${logging.file.max-total-size-gb:10}")
    private int maxTotalSizeGB;

    /**
     * 应用启动时清理过期日志
     */
    @EventListener(ApplicationReadyEvent.class)
    public void cleanupLogsOnStartup() {
        log.info("开始清理过期日志文件...");
        cleanupExpiredLogs();
        cleanupByTotalSize();
        log.info("日志清理完成");
    }

    /**
     * 每天凌晨00:05清理过期日志
     */
    @Scheduled(cron = "0 5 0 * * ?")
    public void scheduledCleanupLogs() {
        log.info("定时清理过期日志文件...");
        cleanupExpiredLogs();
        cleanupByTotalSize();
        log.info("定时日志清理完成");
    }

    /**
     * 清理超过指定天数的日志文件
     */
    private void cleanupExpiredLogs() {
        try {
            Path logDir = Paths.get(logPath);
            if (!Files.exists(logDir)) {
                log.warn("日志目录不存在: {}", logPath);
                return;
            }

            LocalDate cutoffDate = LocalDate.now().minusDays(maxHistoryDays);
            final long[] totalSize = {0};
            final int[] deletedCount = {0};

            try (Stream<Path> paths = Files.list(logDir)) {
                deletedCount[0] = (int) paths
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.matches("payment-system\\.\\d{4}-\\d{2}-\\d{2}\\.log");
                    })
                    .filter(path -> {
                        try {
                            LocalDate fileDate = extractDateFromFileName(path.getFileName().toString());
                            if (fileDate != null && fileDate.isBefore(cutoffDate)) {
                                long fileSize = Files.size(path);
                                totalSize[0] += fileSize;
                                Files.delete(path);
                                log.info("删除过期日志文件: {} (大小: {} bytes)", path.getFileName(), fileSize);
                                return true;
                            }
                        } catch (IOException e) {
                            log.error("删除日志文件失败: {}", path, e);
                        }
                        return false;
                    })
                    .count();
            }

            if (deletedCount[0] > 0) {
                log.info("已删除 {} 个过期日志文件，释放空间: {} bytes", deletedCount[0], totalSize[0]);
            } else {
                log.info("没有需要清理的过期日志文件");
            }
        } catch (Exception e) {
            log.error("清理过期日志时发生错误", e);
        }
    }

    /**
     * 根据总大小限制清理日志文件
     * 当日志总大小超过限制时，删除最旧的日志文件
     */
    private void cleanupByTotalSize() {
        try {
            Path logDir = Paths.get(logPath);
            if (!Files.exists(logDir)) {
                return;
            }

            long maxTotalSizeBytes = (long) maxTotalSizeGB * 1024 * 1024 * 1024;
            long currentTotalSize = calculateTotalLogSize(logDir);

            if (currentTotalSize <= maxTotalSizeBytes) {
                log.debug("当前日志总大小: {} bytes，未超过限制: {} bytes", currentTotalSize, maxTotalSizeBytes);
                return;
            }

            log.warn("当前日志总大小: {} bytes，超过限制: {} bytes，开始清理最旧的日志文件", 
                currentTotalSize, maxTotalSizeBytes);

            final long[] currentSize = {currentTotalSize};
            final int[] deletedCount = {0};
            final long[] freedSize = {0};

            try (Stream<Path> paths = Files.list(logDir)) {
                Path[] oldestFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.matches("payment-system\\.\\d{4}-\\d{2}-\\d{2}\\.log");
                    })
                    .sorted(Comparator.comparingLong(path -> {
                        try {
                            return Files.getLastModifiedTime(path).toMillis();
                        } catch (IOException e) {
                            return Long.MAX_VALUE;
                        }
                    }))
                    .toArray(Path[]::new);

                for (Path file : oldestFiles) {
                    if (currentSize[0] <= maxTotalSizeBytes * 0.8) {
                        break;
                    }
                    long fileSize = Files.size(file);
                    Files.delete(file);
                    currentSize[0] -= fileSize;
                    freedSize[0] += fileSize;
                    deletedCount[0]++;
                    log.info("删除最旧的日志文件: {} (大小: {} bytes)", file.getFileName(), fileSize);
                }
            }

            if (deletedCount[0] > 0) {
                log.warn("已删除 {} 个最旧的日志文件，释放空间: {} bytes", deletedCount[0], freedSize[0]);
            }
        } catch (Exception e) {
            log.error("根据总大小清理日志时发生错误", e);
        }
    }

    /**
     * 计算日志目录的总大小
     */
    private long calculateTotalLogSize(Path logDir) throws IOException {
        try (Stream<Path> paths = Files.list(logDir)) {
            return paths
                .filter(Files::isRegularFile)
                .filter(path -> {
                    String fileName = path.getFileName().toString();
                    return fileName.startsWith("payment-system") && fileName.endsWith(".log");
                })
                .mapToLong(path -> {
                    try {
                        return Files.size(path);
                    } catch (IOException e) {
                        return 0;
                    }
                })
                .sum();
        }
    }

    /**
     * 从文件名中提取日期
     */
    private LocalDate extractDateFromFileName(String fileName) {
        try {
            String dateStr = fileName.substring("payment-system.".length(), fileName.length() - ".log".length());
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            log.warn("无法从文件名提取日期: {}", fileName);
            return null;
        }
    }
}