package io.javafxboot.util;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件操作工具类
 * 提供常用的文件操作方法
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
public class FileUtil {
    
    /**
     * 读取文件内容为字符串
     */
    public static String readFile(String filePath) {
        return readFile(filePath, "UTF-8");
    }
    
    /**
     * 读取文件内容为字符串（指定编码）
     */
    public static String readFile(String filePath, String charset) {
        try {
            Path path = Paths.get(filePath);
            return new String(Files.readAllBytes(path), charset);
        } catch (IOException e) {
            log.error("读取文件失败: {}", filePath, e);
            return null;
        }
    }
    
    /**
     * 读取文件内容为字节数组
     */
    public static byte[] readFileBytes(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.readAllBytes(path);
        } catch (IOException e) {
            log.error("读取文件失败: {}", filePath, e);
            return null;
        }
    }
    
    /**
     * 按行读取文件
     */
    public static List<String> readLines(String filePath) {
        return readLines(filePath, "UTF-8");
    }
    
    /**
     * 按行读取文件（指定编码）
     */
    public static List<String> readLines(String filePath, String charset) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), charset))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            log.error("读取文件失败: {}", filePath, e);
        }
        return lines;
    }
    
    /**
     * 写入文件
     */
    public static boolean writeFile(String filePath, String content) {
        return writeFile(filePath, content, "UTF-8");
    }
    
    /**
     * 写入文件（指定编码）
     */
    public static boolean writeFile(String filePath, String content, String charset) {
        try {
            Path path = Paths.get(filePath);
            // 确保父目录存在
            Files.createDirectories(path.getParent());
            Files.write(path, content.getBytes(charset));
            return true;
        } catch (IOException e) {
            log.error("写入文件失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 写入文件（字节数组）
     */
    public static boolean writeFile(String filePath, byte[] bytes) {
        try {
            Path path = Paths.get(filePath);
            // 确保父目录存在
            Files.createDirectories(path.getParent());
            Files.write(path, bytes);
            return true;
        } catch (IOException e) {
            log.error("写入文件失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 追加内容到文件
     */
    public static boolean appendFile(String filePath, String content) {
        return appendFile(filePath, content, "UTF-8");
    }
    
    /**
     * 追加内容到文件（指定编码）
     */
    public static boolean appendFile(String filePath, String content, String charset) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath, true), charset))) {
            writer.write(content);
            writer.newLine();
            return true;
        } catch (IOException e) {
            log.error("追加文件失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 复制文件
     */
    public static boolean copyFile(String sourcePath, String targetPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path target = Paths.get(targetPath);
            // 确保目标目录存在
            Files.createDirectories(target.getParent());
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            log.error("复制文件失败: {} -> {}", sourcePath, targetPath, e);
            return false;
        }
    }
    
    /**
     * 移动文件
     */
    public static boolean moveFile(String sourcePath, String targetPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path target = Paths.get(targetPath);
            // 确保目标目录存在
            Files.createDirectories(target.getParent());
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            log.error("移动文件失败: {} -> {}", sourcePath, targetPath, e);
            return false;
        }
    }
    
    /**
     * 删除文件
     */
    public static boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("删除文件失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 删除目录（递归删除）
     */
    public static boolean deleteDirectory(String dirPath) {
        try {
            Path path = Paths.get(dirPath);
            if (Files.exists(path)) {
                Files.walk(path)
                        .sorted((a, b) -> b.compareTo(a)) // 先删除文件，再删除目录
                        .forEach(p -> {
                            try {
                                Files.delete(p);
                            } catch (IOException e) {
                                log.warn("删除文件/目录失败: {}", p, e);
                            }
                        });
            }
            return true;
        } catch (IOException e) {
            log.error("删除目录失败: {}", dirPath, e);
            return false;
        }
    }
    
    /**
     * 创建目录
     */
    public static boolean createDirectory(String dirPath) {
        try {
            Path path = Paths.get(dirPath);
            Files.createDirectories(path);
            return true;
        } catch (IOException e) {
            log.error("创建目录失败: {}", dirPath, e);
            return false;
        }
    }
    
    /**
     * 判断文件是否存在
     */
    public static boolean exists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * 判断是否为文件
     */
    public static boolean isFile(String filePath) {
        return Files.isRegularFile(Paths.get(filePath));
    }
    
    /**
     * 判断是否为目录
     */
    public static boolean isDirectory(String filePath) {
        return Files.isDirectory(Paths.get(filePath));
    }
    
    /**
     * 获取文件大小（字节）
     */
    public static long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", filePath, e);
            return -1;
        }
    }
    
    /**
     * 获取文件扩展名
     */
    public static String getExtension(String filePath) {
        if (StringUtil.isBlank(filePath)) {
            return "";
        }
        int lastDotIndex = filePath.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filePath.length() - 1) {
            return "";
        }
        return filePath.substring(lastDotIndex + 1).toLowerCase();
    }
    
    /**
     * 获取文件名（不含路径）
     */
    public static String getFileName(String filePath) {
        if (StringUtil.isBlank(filePath)) {
            return "";
        }
        Path path = Paths.get(filePath);
        return path.getFileName().toString();
    }
    
    /**
     * 获取文件名（不含扩展名）
     */
    public static String getFileNameWithoutExtension(String filePath) {
        String fileName = getFileName(filePath);
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return fileName;
        }
        return fileName.substring(0, lastDotIndex);
    }
    
    /**
     * 获取文件所在目录
     */
    public static String getParentPath(String filePath) {
        if (StringUtil.isBlank(filePath)) {
            return "";
        }
        Path path = Paths.get(filePath);
        Path parent = path.getParent();
        return parent != null ? parent.toString() : "";
    }
    
    /**
     * 格式化文件大小
     */
    public static String formatFileSize(long size) {
        if (size < 0) {
            return "未知";
        }
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
}

