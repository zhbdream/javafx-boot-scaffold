-- SSH 运维模块增量脚本（已有 javafx_boot 库时手动执行）
-- 适用于从旧版本升级，若已启用 app.init-ssh-schema=true 可跳过

USE `javafx_boot`;

CREATE TABLE IF NOT EXISTS `ssh_server_group` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_name` (`group_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SSH服务器分组';

CREATE TABLE IF NOT EXISTS `ssh_server` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_id` bigint(20) NOT NULL COMMENT '分组ID',
  `name` varchar(100) NOT NULL COMMENT '服务器名称',
  `host` varchar(255) NOT NULL COMMENT '主机地址',
  `port` int(11) DEFAULT '22' COMMENT 'SSH端口',
  `username` varchar(100) NOT NULL COMMENT '用户名',
  `auth_type` varchar(20) DEFAULT 'PASSWORD' COMMENT '认证方式：PASSWORD/KEY',
  `password_enc` text COMMENT '加密密码',
  `private_key_enc` text COMMENT '加密私钥',
  `passphrase_enc` text COMMENT '加密私钥口令',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_group_id` (`group_id`),
  KEY `idx_host` (`host`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SSH服务器';

INSERT INTO `ssh_server_group` (`group_name`, `description`, `sort_order`, `status`)
SELECT '默认分组', '示例分组，可在运维中心修改', 0, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `ssh_server_group` LIMIT 1);

INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `permission_type`, `parent_id`, `path`, `icon`, `sort_order`, `status`)
SELECT 'SSH_OPS', '运维中心', 'MENU', 0, '/ops/ssh', 'server', 5, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `permission_code` = 'SSH_OPS');

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, p.id FROM `sys_permission` p
WHERE p.permission_code = 'SSH_OPS'
  AND NOT EXISTS (
    SELECT 1 FROM `sys_role_permission` rp WHERE rp.role_id = 1 AND rp.permission_id = p.id
  );
