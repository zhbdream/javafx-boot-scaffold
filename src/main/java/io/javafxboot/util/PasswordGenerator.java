package io.javafxboot.util;

/**
 * 密码哈希生成工具（用于生成数据库初始化脚本中的密码哈希）
 * 
 * 使用方法：
 * 1. 直接运行 main 方法，会生成 admin123 的 BCrypt 哈希值
 * 2. 或者传入参数：java PasswordGenerator <密码>
 * 
 * 输出示例：
 * ========================================
 * 密码哈希生成工具
 * ========================================
 * 原始密码: admin123
 * BCrypt 哈希值: $2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
 * 
 * SQL 更新语句:
 * UPDATE sys_user SET password = '$2a$10$...' WHERE username = 'admin';
 * 
 * 验证测试: true
 * ========================================
 * 
 * @author ceadeal
 * @date 2024
 */
public class PasswordGenerator {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("密码哈希生成工具");
        System.out.println("========================================");
        
        // 支持命令行参数
        String password;
        if (args != null && args.length > 0 && !args[0].isEmpty()) {
            password = args[0];
            System.out.println("使用命令行参数中的密码");
        } else {
            password = "admin123";
            System.out.println("使用默认密码: admin123");
        }
        
        System.out.println();
        
        // 生成哈希值
        String hash = SecurityUtil.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("BCrypt 哈希值: " + hash);
        System.out.println();
        
        // 生成 SQL 更新语句
        System.out.println("SQL 更新语句:");
        System.out.println("UPDATE sys_user SET password = '" + hash + "' WHERE username = 'admin';");
        System.out.println();
        
        // 验证测试
        boolean verified = SecurityUtil.matches(password, hash);
        System.out.println("验证测试: " + verified);
        
        if (verified) {
            System.out.println("✓ 密码哈希生成成功，可以用于数据库更新");
        } else {
            System.out.println("✗ 密码验证失败，请检查代码");
        }
        
        System.out.println("========================================");
    }
}

