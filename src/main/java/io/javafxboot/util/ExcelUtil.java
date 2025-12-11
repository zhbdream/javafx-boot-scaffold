package io.javafxboot.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel 工具类
 * 提供 Excel 文件的读写功能
 * 支持 .xls 和 .xlsx 格式
 *
 * @author ceadeal
 * @date 2024
 */
@Slf4j
public class ExcelUtil {
    
    /**
     * 读取Excel文件
     *
     * @param filePath Excel文件路径
     * @return 数据列表，每行是一个List<String>
     */
    public static List<List<String>> readExcel(String filePath) {
        return readExcel(filePath, 0); // 默认读取第一个Sheet
    }
    
    /**
     * 读取Excel文件（指定Sheet索引）
     *
     * @param filePath Excel文件路径
     * @param sheetIndex Sheet索引（从0开始）
     * @return 数据列表，每行是一个List<String>
     */
    public static List<List<String>> readExcel(String filePath, int sheetIndex) {
        List<List<String>> data = new ArrayList<>();
        
        if (StringUtil.isBlank(filePath) || !FileUtil.exists(filePath)) {
            log.error("Excel文件不存在: {}", filePath);
            return data;
        }
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(filePath, fis)) {
            
            if (workbook == null) {
                log.error("无法创建Workbook，文件格式可能不支持: {}", filePath);
                return data;
            }
            
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            if (sheet == null) {
                log.warn("Sheet索引 {} 不存在", sheetIndex);
                return data;
            }
            
            // 读取所有行
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    data.add(new ArrayList<>());
                    continue;
                }
                
                List<String> rowData = new ArrayList<>();
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j);
                    String cellValue = getCellValue(cell);
                    rowData.add(cellValue);
                }
                data.add(rowData);
            }
            
            log.info("读取Excel成功: {}，共 {} 行", filePath, data.size());
            
        } catch (Exception e) {
            log.error("读取Excel失败: {}", filePath, e);
        }
        
        return data;
    }
    
    /**
     * 读取Excel文件（指定Sheet名称）
     *
     * @param filePath Excel文件路径
     * @param sheetName Sheet名称
     * @return 数据列表，每行是一个List<String>
     */
    public static List<List<String>> readExcelBySheetName(String filePath, String sheetName) {
        List<List<String>> data = new ArrayList<>();
        
        if (StringUtil.isBlank(filePath) || !FileUtil.exists(filePath)) {
            log.error("Excel文件不存在: {}", filePath);
            return data;
        }
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(filePath, fis)) {
            
            if (workbook == null) {
                log.error("无法创建Workbook，文件格式可能不支持: {}", filePath);
                return data;
            }
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                log.warn("Sheet名称 '{}' 不存在", sheetName);
                return data;
            }
            
            // 读取所有行
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    data.add(new ArrayList<>());
                    continue;
                }
                
                List<String> rowData = new ArrayList<>();
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j);
                    String cellValue = getCellValue(cell);
                    rowData.add(cellValue);
                }
                data.add(rowData);
            }
            
            log.info("读取Excel成功: {}，Sheet: {}，共 {} 行", filePath, sheetName, data.size());
            
        } catch (Exception e) {
            log.error("读取Excel失败: {}", filePath, e);
        }
        
        return data;
    }
    
    /**
     * 写入Excel文件
     *
     * @param filePath Excel文件路径
     * @param data 数据列表，每行是一个List<String>
     * @return 是否成功
     */
    public static boolean writeExcel(String filePath, List<List<String>> data) {
        return writeExcel(filePath, data, "Sheet1");
    }
    
    /**
     * 写入Excel文件（指定Sheet名称）
     *
     * @param filePath Excel文件路径
     * @param data 数据列表，每行是一个List<String>
     * @param sheetName Sheet名称
     * @return 是否成功
     */
    public static boolean writeExcel(String filePath, List<List<String>> data, String sheetName) {
        if (StringUtil.isBlank(filePath) || data == null) {
            log.error("参数错误: filePath={}, data=null", filePath);
            return false;
        }
        
        // 根据文件扩展名确定格式
        boolean isXlsx = filePath.toLowerCase().endsWith(".xlsx");
        
        try (Workbook workbook = isXlsx ? new XSSFWorkbook() : new HSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(filePath)) {
            
            Sheet sheet = workbook.createSheet(sheetName);
            
            // 写入数据
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i);
                List<String> rowData = data.get(i);
                
                if (rowData != null) {
                    for (int j = 0; j < rowData.size(); j++) {
                        Cell cell = row.createCell(j);
                        String value = rowData.get(j);
                        cell.setCellValue(value != null ? value : "");
                    }
                }
            }
            
            workbook.write(fos);
            log.info("写入Excel成功: {}，共 {} 行", filePath, data.size());
            return true;
            
        } catch (Exception e) {
            log.error("写入Excel失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 写入Excel文件（带表头）
     *
     * @param filePath Excel文件路径
     * @param headers 表头列表
     * @param data 数据列表，每行是一个List<String>
     * @return 是否成功
     */
    public static boolean writeExcelWithHeaders(String filePath, List<String> headers, List<List<String>> data) {
        return writeExcelWithHeaders(filePath, headers, data, "Sheet1");
    }
    
    /**
     * 写入Excel文件（带表头，指定Sheet名称）
     *
     * @param filePath Excel文件路径
     * @param headers 表头列表
     * @param data 数据列表，每行是一个List<String>
     * @param sheetName Sheet名称
     * @return 是否成功
     */
    public static boolean writeExcelWithHeaders(String filePath, List<String> headers, List<List<String>> data, String sheetName) {
        if (StringUtil.isBlank(filePath) || headers == null || data == null) {
            log.error("参数错误");
            return false;
        }
        
        // 根据文件扩展名确定格式
        boolean isXlsx = filePath.toLowerCase().endsWith(".xlsx");
        
        try (Workbook workbook = isXlsx ? new XSSFWorkbook() : new HSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(filePath)) {
            
            Sheet sheet = workbook.createSheet(sheetName);
            
            // 创建样式（表头加粗）
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            
            // 写入表头
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            
            // 写入数据
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i + 1);
                List<String> rowData = data.get(i);
                
                if (rowData != null) {
                    for (int j = 0; j < rowData.size(); j++) {
                        Cell cell = row.createCell(j);
                        String value = rowData.get(j);
                        cell.setCellValue(value != null ? value : "");
                    }
                }
            }
            
            workbook.write(fos);
            log.info("写入Excel成功: {}，表头: {} 列，数据: {} 行", filePath, headers.size(), data.size());
            return true;
            
        } catch (Exception e) {
            log.error("写入Excel失败: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * 创建Workbook（根据文件格式）
     */
    private static Workbook createWorkbook(String filePath, FileInputStream fis) throws IOException {
        if (filePath.toLowerCase().endsWith(".xlsx")) {
            return new XSSFWorkbook(fis);
        } else if (filePath.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(fis);
        } else {
            log.error("不支持的文件格式: {}", filePath);
            return null;
        }
    }
    
    /**
     * 获取单元格值（字符串格式）
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    java.util.Date dateValue = cell.getDateCellValue();
                    return DateUtil.format(DateUtil.toLocalDateTime(dateValue), "yyyy-MM-dd HH:mm:ss");
                } else {
                    // 处理数字，避免科学计数法
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }
    
    /**
     * 检查是否支持Excel操作
     */
    public static boolean isSupported() {
        try {
            Class.forName("org.apache.poi.ss.usermodel.Workbook");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    
    /**
     * 获取Sheet数量
     */
    public static int getSheetCount(String filePath) {
        if (StringUtil.isBlank(filePath) || !FileUtil.exists(filePath)) {
            return 0;
        }
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(filePath, fis)) {
            
            if (workbook == null) {
                return 0;
            }
            
            return workbook.getNumberOfSheets();
            
        } catch (Exception e) {
            log.error("获取Sheet数量失败: {}", filePath, e);
            return 0;
        }
    }
    
    /**
     * 获取所有Sheet名称
     */
    public static List<String> getSheetNames(String filePath) {
        List<String> sheetNames = new ArrayList<>();
        
        if (StringUtil.isBlank(filePath) || !FileUtil.exists(filePath)) {
            return sheetNames;
        }
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(filePath, fis)) {
            
            if (workbook == null) {
                return sheetNames;
            }
            
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                sheetNames.add(workbook.getSheetName(i));
            }
            
        } catch (Exception e) {
            log.error("获取Sheet名称失败: {}", filePath, e);
        }
        
        return sheetNames;
    }
}
