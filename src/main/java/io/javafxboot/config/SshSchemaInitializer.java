package io.javafxboot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

/**
 * 旧库升级：自动创建 SSH 运维相关表（幂等）。
 */
@Slf4j
@Component
public class SshSchemaInitializer implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Value("${app.init-ssh-schema:true}")
    private boolean initSshSchema;

    @Override
    public void run(ApplicationArguments args) {
        if (!initSshSchema) {
            return;
        }
        try {
            if (isH2()) {
                ensureH2Tables();
            } else {
                ensureMysqlTables();
            }
            ensureDefaultGroup();
            log.info("SSH 运维表结构检查完成");
        } catch (Exception e) {
            log.error("SSH 表结构初始化失败", e);
        }
    }

    private boolean isH2() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            return meta.getDatabaseProductName().toUpperCase().contains("H2");
        }
    }

    private void ensureMysqlTables() {
        jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `ssh_server_group` ("
                        + "  `id` bigint(20) NOT NULL AUTO_INCREMENT,"
                        + "  `group_name` varchar(100) NOT NULL,"
                        + "  `description` varchar(255) DEFAULT NULL,"
                        + "  `sort_order` int(11) DEFAULT '0',"
                        + "  `status` tinyint(1) DEFAULT '1',"
                        + "  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,"
                        + "  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                        + "  PRIMARY KEY (`id`),"
                        + "  UNIQUE KEY `uk_group_name` (`group_name`)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SSH服务器分组'");

        jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS `ssh_server` ("
                        + "  `id` bigint(20) NOT NULL AUTO_INCREMENT,"
                        + "  `group_id` bigint(20) NOT NULL,"
                        + "  `name` varchar(100) NOT NULL,"
                        + "  `host` varchar(255) NOT NULL,"
                        + "  `port` int(11) DEFAULT '22',"
                        + "  `username` varchar(100) NOT NULL,"
                        + "  `auth_type` varchar(20) DEFAULT 'PASSWORD',"
                        + "  `password_enc` text,"
                        + "  `private_key_enc` text,"
                        + "  `passphrase_enc` text,"
                        + "  `remark` varchar(255) DEFAULT NULL,"
                        + "  `status` tinyint(1) DEFAULT '1',"
                        + "  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,"
                        + "  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                        + "  PRIMARY KEY (`id`),"
                        + "  KEY `idx_group_id` (`group_id`),"
                        + "  KEY `idx_host` (`host`)"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SSH服务器'");
    }

    private void ensureH2Tables() {
        jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS ssh_server_group ("
                        + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                        + "  group_name VARCHAR(100) NOT NULL,"
                        + "  description VARCHAR(255),"
                        + "  sort_order INT DEFAULT 0,"
                        + "  status TINYINT DEFAULT 1,"
                        + "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                        + "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ")");
        try {
            jdbcTemplate.execute("CREATE UNIQUE INDEX IF NOT EXISTS uk_ssh_group_name ON ssh_server_group(group_name)");
        } catch (Exception e) {
            log.debug("H2 索引可能已存在: {}", e.getMessage());
        }

        jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS ssh_server ("
                        + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                        + "  group_id BIGINT NOT NULL,"
                        + "  name VARCHAR(100) NOT NULL,"
                        + "  host VARCHAR(255) NOT NULL,"
                        + "  port INT DEFAULT 22,"
                        + "  username VARCHAR(100) NOT NULL,"
                        + "  auth_type VARCHAR(20) DEFAULT 'PASSWORD',"
                        + "  password_enc CLOB,"
                        + "  private_key_enc CLOB,"
                        + "  passphrase_enc CLOB,"
                        + "  remark VARCHAR(255),"
                        + "  status TINYINT DEFAULT 1,"
                        + "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                        + "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ")");
        try {
            jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_ssh_server_group ON ssh_server(group_id)");
        } catch (Exception e) {
            log.debug("H2 索引可能已存在: {}", e.getMessage());
        }
    }

    private void ensureDefaultGroup() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ssh_server_group", Integer.class);
        if (count != null && count > 0) {
            return;
        }
        jdbcTemplate.update(
                "INSERT INTO ssh_server_group (group_name, description, sort_order, status) VALUES (?, ?, ?, ?)",
                "默认分组", "示例分组，可在运维中心修改", 0, 1);
        log.info("已写入 SSH 默认分组");
    }
}
