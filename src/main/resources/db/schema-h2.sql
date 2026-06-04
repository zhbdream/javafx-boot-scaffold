-- H2 内存数据库初始化脚本（Demo 模式，兼容 MySQL 语法 MODE=MySQL）

DROP TABLE IF EXISTS sys_operate_log;
DROP TABLE IF EXISTS ssh_server;
DROP TABLE IF EXISTS ssh_server_group;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(255) NOT NULL,
  nickname VARCHAR(50),
  email VARCHAR(100),
  phone VARCHAR(20),
  avatar VARCHAR(255),
  status TINYINT DEFAULT 1,
  last_login_time TIMESTAMP,
  last_login_ip VARCHAR(50),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_username ON sys_user(username);

CREATE TABLE sys_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_code VARCHAR(50) NOT NULL,
  role_name VARCHAR(50) NOT NULL,
  description VARCHAR(255),
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_role_code ON sys_role(role_code);

CREATE TABLE sys_permission (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  permission_code VARCHAR(50) NOT NULL,
  permission_name VARCHAR(50) NOT NULL,
  permission_type VARCHAR(20) DEFAULT 'MENU',
  parent_id BIGINT DEFAULT 0,
  path VARCHAR(255),
  icon VARCHAR(50),
  sort_order INT DEFAULT 0,
  description VARCHAR(255),
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_permission_code ON sys_permission(permission_code);

CREATE TABLE sys_user_role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_user_role ON sys_user_role(user_id, role_id);

CREATE TABLE sys_role_permission (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_role_permission ON sys_role_permission(role_id, permission_id);

INSERT INTO sys_user (username, password, nickname, email, status) VALUES
('admin', '$2a$10$rKqJ5qJ5qJ5qJ5qJ5qJ5uO5qJ5qJ5qJ5qJ5qJ5qJ5qJ5qJ5qJ5qJ5q', '系统管理员', 'admin@example.com', 1);

INSERT INTO sys_role (role_code, role_name, description, status) VALUES
('ADMIN', '管理员', '系统管理员，拥有所有权限', 1),
('USER', '普通用户', '普通用户，拥有基础权限', 1);

INSERT INTO sys_permission (permission_code, permission_name, permission_type, parent_id, path, icon, sort_order, status) VALUES
('SYSTEM', '系统管理', 'MENU', 0, '/system', 'system', 1, 1),
('USER_MANAGE', '用户管理', 'MENU', 1, '/system/user', 'user', 1, 1),
('ROLE_MANAGE', '角色管理', 'MENU', 1, '/system/role', 'role', 2, 1),
('PERMISSION_MANAGE', '权限管理', 'MENU', 1, '/system/permission', 'permission', 3, 1),
('OPERATE_LOG', '操作日志', 'MENU', 1, '/system/log', 'log', 4, 1),
('CODE_GEN', '代码生成', 'MENU', 1, '/devtools/codegen', 'codegen', 5, 1),
('DB_BROWSER', '数据库浏览器', 'MENU', 1, '/devtools/db-browser', 'database', 6, 1),
('TOOLBOX', '工具箱', 'MENU', 0, '/toolbox', 'toolbox', 3, 1),
('SELENIUM', 'Selenium工具', 'MENU', 0, '/selenium', 'selenium', 4, 1),
('SELENIUM_RUN', '运行脚本', 'BUTTON', 9, '/selenium/run', NULL, 1, 1),
('SSH_OPS', '运维中心', 'MENU', 0, '/ops/ssh', 'server', 5, 1);

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11);

CREATE TABLE sys_operate_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  username VARCHAR(50),
  module VARCHAR(50),
  operate_type VARCHAR(20),
  method VARCHAR(255),
  request_param CLOB,
  response_result CLOB,
  ip VARCHAR(50),
  location VARCHAR(255),
  status TINYINT DEFAULT 1,
  error_msg CLOB,
  operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  cost_time BIGINT
);

CREATE INDEX idx_operate_log_user ON sys_operate_log(user_id);
CREATE INDEX idx_operate_log_time ON sys_operate_log(operate_time);
CREATE INDEX idx_operate_log_module ON sys_operate_log(module);

CREATE TABLE ssh_server_group (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  group_name VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  sort_order INT DEFAULT 0,
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_ssh_group_name ON ssh_server_group(group_name);

CREATE TABLE ssh_server (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  group_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  host VARCHAR(255) NOT NULL,
  port INT DEFAULT 22,
  username VARCHAR(100) NOT NULL,
  auth_type VARCHAR(20) DEFAULT 'PASSWORD',
  password_enc CLOB,
  private_key_enc CLOB,
  passphrase_enc CLOB,
  remark VARCHAR(255),
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ssh_server_group ON ssh_server(group_id);

INSERT INTO ssh_server_group (group_name, description, sort_order, status) VALUES
('默认分组', '示例分组，可在运维中心修改', 0, 1);
