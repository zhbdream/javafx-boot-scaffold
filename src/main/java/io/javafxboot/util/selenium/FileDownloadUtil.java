package io.javafxboot.util.selenium;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 文件下载工具类
 * 提供文件下载相关的功能
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
@Component
public class FileDownloadUtil {
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private WebDriver webDriver;
    
    /**
     * 默认下载目录
     */
    private static final String DEFAULT_DOWNLOAD_DIR = "downloads";
    
    /**
     * 等待文件下载完成（根据文件大小不再变化判断）
     */
    public File waitForDownload(String fileName, String downloadDir) {
        return waitForDownload(fileName, downloadDir, 60);
    }
    
    /**
     * 等待文件下载完成（指定超时时间）
     */
    public File waitForDownload(String fileName, String downloadDir, int timeoutSeconds) {
        Path downloadPath = Paths.get(downloadDir, fileName);
        File file = downloadPath.toFile();
        
        long startTime = System.currentTimeMillis();
        long lastSize = 0;
        int stableCount = 0;
        
        while (System.currentTimeMillis() - startTime < timeoutSeconds * 1000L) {
            if (file.exists()) {
                long currentSize = file.length();
                
                // 如果文件大小稳定（连续3次检查大小不变），认为下载完成
                if (currentSize == lastSize && currentSize > 0) {
                    stableCount++;
                    if (stableCount >= 3) {
                        log.info("文件下载完成: {}", downloadPath.toAbsolutePath());
                        return file;
                    }
                } else {
                    stableCount = 0;
                }
                
                lastSize = currentSize;
            }
            
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("等待下载被中断", e);
                break;
            }
        }
        
        if (file.exists()) {
            log.warn("文件下载可能未完成，但已超时: {}", downloadPath.toAbsolutePath());
            return file;
        } else {
            log.error("文件下载超时，文件不存在: {}", downloadPath.toAbsolutePath());
            return null;
        }
    }
    
    /**
     * 检查文件是否存在
     */
    public boolean fileExists(String fileName, String downloadDir) {
        Path filePath = Paths.get(downloadDir, fileName);
        return Files.exists(filePath);
    }
    
    /**
     * 删除下载的文件
     */
    public boolean deleteFile(String fileName, String downloadDir) {
        Path filePath = Paths.get(downloadDir, fileName);
        try {
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                log.info("删除文件成功: {}", filePath.toAbsolutePath());
            }
            return deleted;
        } catch (Exception e) {
            log.error("删除文件失败: {}", filePath.toAbsolutePath(), e);
            return false;
        }
    }
    
    /**
     * 获取文件大小
     */
    public long getFileSize(String fileName, String downloadDir) {
        Path filePath = Paths.get(downloadDir, fileName);
        if (Files.exists(filePath)) {
            try {
                return Files.size(filePath);
            } catch (Exception e) {
                log.error("获取文件大小失败", e);
                return -1;
            }
        }
        return -1;
    }
    
    /**
     * 点击下载链接并等待下载完成
     */
    public File clickAndWaitForDownload(WebElement downloadLink, String expectedFileName, String downloadDir) {
        return clickAndWaitForDownload(downloadLink, expectedFileName, downloadDir, 60);
    }
    
    /**
     * 点击下载链接并等待下载完成（指定超时时间）
     */
    public File clickAndWaitForDownload(WebElement downloadLink, String expectedFileName, 
                                       String downloadDir, int timeoutSeconds) {
        // 确保下载目录存在
        try {
            Path dirPath = Paths.get(downloadDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
        } catch (Exception e) {
            log.error("创建下载目录失败", e);
            return null;
        }
        
        // 点击下载链接
        downloadLink.click();
        log.info("点击下载链接，等待文件下载: {}", expectedFileName);
        
        // 等待下载完成
        return waitForDownload(expectedFileName, downloadDir, timeoutSeconds);
    }
    
    /**
     * 生成带时间戳的文件名
     */
    public String generateFileName(String originalFileName) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String nameWithoutExt = originalFileName.substring(0, originalFileName.lastIndexOf("."));
        String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
        return nameWithoutExt + "_" + timestamp + ext;
    }
}

