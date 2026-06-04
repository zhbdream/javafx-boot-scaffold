# JavaFX Boot Scaffold

<div align="center">

![Java](https://img.shields.io/badge/Java-1.8-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen.svg)
![JavaFX](https://img.shields.io/badge/JavaFX-8-blue.svg)
![License](https://img.shields.io/badge/License-Apache--2.0-green.svg)
![Gitee](https://img.shields.io/badge/Gitee-zhbdream%2Fjavafx--boot--scaffold-red.svg)

**一个基于 JavaFX + Spring Boot 的桌面应用脚手架项目，集成常用功能模块，开箱即用**

[功能特性](#-功能特性) • [界面预览](#-界面预览) • [快速开始](#-快速开始) • [项目结构](#-项目结构) • [配置说明](#-配置说明)

</div>

---

## 📖 项目简介

`JavaFX Boot Scaffold` 是基于 **JavaFX + Spring Boot** 的企业级桌面应用脚手架，集成 RBAC 权限、代码生成器、数据库浏览器、开发者工具箱、**SSH 运维中心**、Selenium 自动化、操作日志与主题系统，支持 H2 Demo 零配置启动，适合快速搭建 JavaFX 桌面管理应用。

### ✨ 核心特性

- 🎨 **现代化 UI 设计**：默认暗色科技风，支持亮/暗/自定义配色与 Material 风格
- 🔐 **完整的权限系统**：用户、角色、权限三级权限管理，支持细粒度权限控制
- 🖥 **SSH 运维中心**：服务器分组、多标签 SSH 终端、批量命令、资源监控、批量端口检测
- 🤖 **Selenium 自动化集成**：内置 Selenium WebDriver，支持浏览器自动化操作
- 📝 **操作日志记录**：基于 AOP 的操作日志记录，支持异步保存
- ⚡ **全局异常处理**：统一的异常处理机制，优雅的错误提示
- 🛠️ **丰富的工具类库**：日期、字符串、文件、JSON、HTTP、Excel 等常用工具类
- ⚙️ **开发工具**：代码生成器（Entity~FXML 全套）、数据库浏览器（查表/CRUD/统计）
- 📦 **开箱即用**：完善的配置文件和数据库初始化脚本，快速启动项目

## 📸 界面预览

### 主控制台

![主控制台](docs/images/dashboard.png)

### 登录页

![登录页](docs/images/login.png)

### 代码生成器

![代码生成器](docs/images/codegen.png)

### 数据库浏览器

![数据库浏览器](docs/images/db-browser.png)

### 工具箱

![工具箱](docs/images/toolbox.png)

### 用户 / 角色 / 权限管理

![用户管理](docs/images/用户管理.png)

![角色管理](docs/images/角色管理.png)

![权限管理](docs/images/权限管理.png)

### SSH 运维中心

![SSH 运维中心](docs/images/ssh运维中心.png)

| 页面 | 状态 | 文件 |
|------|------|------|
| 主控制台 | ✅ | `dashboard.png` |
| 登录页 | ✅ | `login.png` |
| 代码生成器 | ✅ | `codegen.png` |
| 数据库浏览器 | ✅ | `db-browser.png` |
| 工具箱 | ✅ | `toolbox.png` |
| 用户管理 | ✅ | `用户管理.png` |
| 角色管理 | ✅ | `角色管理.png` |
| 权限管理 | ✅ | `权限管理.png` |
| SSH 运维中心 | ✅ | `ssh运维中心.png` |
| 操作日志 | 待补充 | `operate-log.png` |
| 主题设置 | 待补充 | `theme.png` |

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 1.8+ | JDK 8 内置 JavaFX |
| Spring Boot | 2.7.18 | 核心框架（2.x 末版，兼容 Java 8） |
| MyBatis Plus | 3.5.7 | ORM 框架 |
| MySQL / H2 | 5.7+ / 内存库 | 生产用 MySQL；Demo 模式用 H2 |
| Selenium | 4.10.0 | 浏览器自动化（Java 8 最高兼容 4.10.x） |
| JSch | 0.2.16 | SSH 连接与远程命令执行 |
| Hutool | 5.8.26 | 工具库 |
| FreeMarker | - | 代码生成器模板引擎 |
| ZXing / OpenCC4j | - | 工具箱二维码、简繁转换 |
| Lombok | - | 简化代码 |
| Druid | - | 数据库连接池 |

## 📦 功能模块

### 1. 用户权限管理
- ✅ 用户登录/登出
- ✅ 角色管理
- ✅ 权限管理
- ✅ 用户-角色关联
- ✅ 角色-权限关联
- ✅ 密码加密（BCrypt）
- ✅ Session 管理

### 2. Selenium 自动化
- ✅ Chrome/Firefox/Edge 浏览器支持
- ✅ 无头模式运行
- ✅ 元素定位与操作
- ✅ 页面等待机制
- ✅ 截图功能
- ✅ Cookie 管理
- ✅ JavaScript 执行
- ✅ 文件下载

### 3. 操作日志
- ✅ 基于 AOP 的日志拦截
- ✅ 异步日志保存
- ✅ 操作类型分类
- ✅ 请求参数记录
- ✅ 返回结果记录

### 4. 异常处理
- ✅ 全局异常捕获
- ✅ 业务异常处理
- ✅ 系统异常处理
- ✅ 统一响应格式

### 5. 工具类库
- ✅ **DateUtil**：日期时间处理
- ✅ **StringUtil**：字符串操作
- ✅ **FileUtil**：文件操作
- ✅ **JsonUtil**：JSON 处理
- ✅ **HttpUtil**：HTTP 请求
- ✅ **ExcelUtil**：Excel 读写
- ✅ **ValidationUtil**：数据验证
- ✅ **CollectionUtil**：集合操作
- ✅ **RandomUtil**：随机数生成
- ✅ **ImageUtil**：图片处理

### 6. 开发工具
- ✅ **代码生成器**：JDBC 读表元数据，FreeMarker 生成 Entity / Mapper / Service / Ctrl / FXML
- ✅ **数据库浏览器**：任意表分页查询、通用 CRUD、数值/日期列统计
- ✅ **工具箱**：JSON 可视化、API 测试、编码加密、二维码生成/解析
- ✅ **权限自动补全**：`RbacDataInitializer` 为旧库补全 `CODE_GEN`、`DB_BROWSER`、`TOOLBOX`、`SSH_OPS` 等权限

### 7. SSH 运维中心
- ✅ **服务器分组管理**：分组 CRUD，SSH 密码/私钥 AES 加密存储
- ✅ **多标签 SSH 终端**：PTY Shell 连接，支持多会话并行
- ✅ **批量命令执行**：多机并行执行，结果汇总展示
- ✅ **资源监控**：CPU / 内存 / 磁盘 / 负载采集
- ✅ **批量端口检测**：支持 `80,443,3001` 与 `3000-3010` 端口范围，经 SSH 或 TCP 检测

## 🚀 快速开始

### 环境要求

- JDK 1.8 或更高版本
- Maven 3.6+
- MySQL 5.7+ 或 MySQL 8.0+
- Chrome/Firefox/Edge 浏览器（用于 Selenium）

### 安装步骤

#### 1. 克隆项目

```bash
git clone https://gitee.com/zhbdream/javafx-boot-scaffold.git
cd javafx-boot-scaffold
```

#### 2. 创建数据库（MySQL 模式）

执行数据库初始化脚本：

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

或者手动执行 SQL 文件中的语句。

> **已有数据库升级**：若之前已执行过旧版 schema，启动时自动补全：
> - `RbacDataInitializer`（`app.init-rbac-data: true`）补全缺失权限
> - `SshSchemaInitializer`（`app.init-ssh-schema: true`）创建 SSH 运维表
>
> 也可手动执行 `src/main/resources/db/migration-ssh.sql`

#### 2b. 零配置 Demo 模式（推荐新手体验）

无需安装 MySQL，使用 H2 内存数据库即可运行：

在 IDEA Run Configuration 的 **VM options** 中添加：

```
-Dspring.profiles.active=demo
```

或在 **Active profiles** 中填写 `demo`。Demo 模式会自动初始化数据，默认账号仍为 `admin` / `admin123`，且默认关闭 Selenium 以加快启动。

#### 3. 配置数据库连接

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/javafx_boot?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

#### 4. 配置应用参数（可选）

```yaml
app:
  # 是否启用登录验证（true-需要登录，false-跳过登录直接进入主界面）
  enable-auth: true
```

**开发环境**：复制 `src/main/resources/application-dev.yml.example` 为 `application-dev.yml`，在 IDE 中激活 `dev` profile 即可跳过登录并开启 SQL 日志。

#### 5. 编译运行

```bash
# 编译项目
mvn clean compile

# 运行项目
mvn javafx:run
```

或者使用 IDE（如 IntelliJ IDEA、Eclipse）直接运行 `io.javafxboot.Application` 类的 `main` 方法。

### 默认账号

数据库初始化后，默认管理员账号：

- **用户名**：`admin`
- **密码**：`admin123`

> ⚠️ **安全提示**：生产环境请务必修改默认密码！开发环境可激活 `dev` profile 自动填充测试账号。

## 📋 功能状态

| 模块 | 状态 | 说明 |
|------|------|------|
| 用户登录/登出 | ✅ 已实现 | Session + BCrypt 密码验证 |
| 用户管理 CRUD | ✅ 已实现 | 新增/编辑/启用禁用/重置密码/分配角色 |
| 角色管理 CRUD | ✅ 已实现 | 新增/编辑/删除/分配权限 |
| 权限管理 CRUD | ✅ 已实现 | 树形展示、父级选择、新增/编辑/删除 |
| 登录安全 | ✅ 已实现 | 失败锁定 + Session 超时滑动续期 |
| 操作日志 UI | ✅ 已实现 | 分页查询、日期筛选、Excel 导出 |
| 权限即时刷新 | ✅ 已实现 | 分配角色/权限后菜单自动更新 |
| 动态菜单可见性 | ✅ 已实现 | 按权限码隐藏菜单与快捷卡片 |
| Selenium 脚本运行 | ✅ 已实现 | 自定义 URL + 预设地址 |
| 权限拦截 | ✅ 已实现 | 菜单/按钮级权限码校验 |
| 操作日志 AOP | ✅ 已实现 | 异步记录 Service 层操作 |
| H2 Demo 模式 | ✅ 已实现 | `-Dspring.profiles.active=demo` 零 MySQL 启动 |
| Selenium 集成 | ✅ 已实现 | 可通过 `selenium.enabled` 开关 |
| 全局异常处理 | ✅ 已实现 | 业务/系统异常统一处理 |
| 代码生成器 | ✅ 已实现 | 选表生成 Entity~FXML 全套代码 |
| 数据库浏览器 | ✅ 已实现 | 分页查表、通用 CRUD、列统计 |
| 工具箱 | ✅ 已实现 | JSON/API/编码加密/二维码 |
| SSH 运维中心 | ✅ 已实现 | 分组/终端/批量命令/监控/端口检测 |
| UI 主题系统 | ✅ 已实现 | 亮/暗/自定义配色、Material 风格、HiDPI |

## 🎨 主题与外观

**默认暗色主题**。入口：顶栏「☀ 亮色 / 🎨 主题」、首页「主题与外观」卡片、常用操作、**帮助 → 主题与外观**。

| 能力 | 说明 |
|------|------|
| 暗色 / 亮色 | 一键切换，全局 CSS 即时生效 |
| 自定义配色 | 主色、强调色、背景、面板色，生成 `theme-custom.css` |
| Material 风格 | 圆角、阴影、聚焦环 |
| HiDPI | 启动时 `prism.allowhidpi=true`，可设 UI 缩放（重启生效） |
| 持久化 | `~/.javafx-boot-scaffold/theme.json`（首次启动写入暗色默认） |

默认配置见 `application.yml` → `app.theme`（`mode: dark`）。

## 🧰 工具箱

菜单：**工具箱 → 打开工具箱**（权限码 `TOOLBOX`）

| 标签页 | 功能 |
|--------|------|
| JSON 可视化 | 格式化、校验、压缩、树形结构预览 |
| API 测试 | GET/POST/PUT/DELETE 等，自定义 Header/Body，查看响应 |
| 编码加密 | Base64、MD5、AES/DES、Hex、URL/HTML、摩斯密码、简繁互转、金额大写 |
| 二维码 | 生成（可嵌 Logo）、保存 PNG、图片解析 |

## 🔧 代码生成器

菜单：**开发工具 → 代码生成器**（权限码 `CODE_GEN`）

1. 左侧选择数据表，右侧预览字段结构
2. 配置模块名称、作者、输出目录
3. 默认输出到 `generated/` 目录；勾选「直接写入 src/main」可写入工程源码
4. 生成 9 类文件 + `codegen-output/*-integration.txt` 集成说明（菜单/权限 SQL）
   - 含 `Mapper.java` + `Mapper.xml`（XML 为 resultMap 预留，CRUD 仍由 MyBatis Plus 提供）
5. **Rebuild Project** 后重启应用，按 integration 说明注册菜单

**增强功能：**
- 支持 Ctrl/Shift **多表批量生成**
- 勾选 **自动注册权限** 写入 `sys_permission`（菜单仍需集成向导中的 Main.fxml 步骤）
- 生成 **集成向导** 按钮可预览菜单/Controller 片段
- 模板支持 `BigDecimal` / `LocalDate` / `LocalDateTime` 表单解析
- 有关键字列时自动生成 `Mapper.xml` 分页 SQL

## 🗄 数据库浏览器

菜单：**开发工具 → 数据库浏览器**（权限码 `DB_BROWSER`）

1. 左侧选择任意业务表，右侧分页浏览数据
2. 支持新增、编辑、删除（需表有主键）
3. 「统计」页面对数值列求和/均值、日期列最早/最晚等
4. 旧库缺权限时由 `RbacDataInitializer` 自动补全

## 🖥 SSH 运维中心

菜单：**运维工具 → 运维中心**（权限码 `SSH_OPS`）

| 标签页 | 功能 |
|--------|------|
| 服务器管理 | 分组 CRUD、服务器 CRUD、连接测试；凭据 AES 加密存储 |
| SSH 终端 | 多标签 Shell，选择服务器后「新建终端」 |
| 批量命令 | 多机勾选，并行执行命令，结果表格汇总 |
| 资源监控 | CPU / 内存 / 磁盘 / 负载，支持定时自动刷新 |
| 批量端口检测 | `80,443,3001` 或 `3000-3010`，经 SSH 或 TCP 批量扫描 |

```yaml
app:
  init-ssh-schema: true   # 旧库自动创建 ssh_server / ssh_server_group 表
  ssh:
    secret-key: your-random-key   # SSH 凭据加密密钥，生产环境请修改
    connect-timeout-ms: 10000
    command-timeout-ms: 30000
```

## 📁 项目结构

```
javafx-boot-scaffold/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/javafxboot/
│   │   │       ├── annotation/          # 自定义注解
│   │   │       ├── aspect/              # AOP 切面
│   │   │       ├── codegen/             # 代码生成器（元数据、模板、集成）
│   │   │       ├── config/              # 配置类（含 theme/ 主题系统）
│   │   │       ├── ctrl/                # 控制器
│   │   │       ├── dbbrowser/           # 数据库浏览器
│   │   │       ├── ssh/                 # SSH 运维（连接、监控、端口检测）
│   │   │       ├── toolbox/             # 工具箱（JSON/API/编码/二维码）
│   │   │       ├── entity/              # 实体类
│   │   │       ├── exception/           # 异常类
│   │   │       ├── mapper/              # MyBatis Mapper
│   │   │       ├── service/             # 服务层
│   │   │       ├── util/                # 工具类
│   │   │       │   └── selenium/        # Selenium 工具类
│   │   │       └── view/                # 视图类
│   │   └── resources/
│   │       ├── application.yml          # 应用配置
│   │       ├── application-dev.yml.example  # 开发环境配置模板
│   │       ├── codegen/templates/       # FreeMarker 代码模板
│   │       ├── db/                      # 数据库脚本
│   │       ├── fxml/                    # FXML 界面文件
│   │       ├── css/                     # 样式文件（含 themes/ 亮暗主题）
│   │       ├── mapper/                  # MyBatis XML
│   │       └── icon/                    # 图标资源
│   └── test/                            # 测试代码
├── pom.xml                              # Maven 配置
└── README.md                            # 项目说明
```

## ⚙️ 配置说明

### 数据库配置

```yaml
spring:
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/javafx_boot
    username: root
    password: root
```

### Selenium 配置

```yaml
selenium:
  enabled: true                 # 是否启用（false 可加快启动）
  browser-type: chrome          # 浏览器类型: chrome, firefox, edge
  headless: false               # 是否无头模式
  implicit-wait: 10             # 隐式等待时间（秒）
  page-load-timeout: 30         # 页面加载超时时间（秒）
  driver-path:                  # 驱动路径（留空则自动下载）
  window-size: 1920,1080        # 窗口大小
```

### 登录验证配置

```yaml
app:
  enable-auth: true             # 是否启用登录验证（默认 true）
  init-default-admin: true      # 启动时自动修复 admin 默认密码（生产建议 false）
  login:
    max-attempts: 5             # 连续登录失败次数上限
    lock-minutes: 15            # 超出后锁定分钟数
  session:
    timeout-minutes: 120        # Session 超时（分钟），操作时滑动续期
```

Session 由 `SessionManager` 管理（内存 Token + 超时，适合单机桌面应用）。
连续登录失败超过 `max-attempts` 后将临时锁定；每次有效操作会续期 Session。
首次导入数据库后，若 admin 无法登录，`DefaultAdminInitializer` 会自动将密码重置为 `admin123`。

### 主题配置

```yaml
app:
  theme:
    mode: dark                  # 默认暗色；可选 light / custom
    material-style: true
    primary-color: "#0891b2"
    accent-color: "#6366f1"
    background-color: "#0b1120"
    surface-color: "#151d2e"
    ui-scale: 0                 # 0=自动 HiDPI，1.0~2.0 手动缩放
```

用户切换主题后会写入 `~/.javafx-boot-scaffold/theme.json`，下次启动优先读取用户偏好。

### 运行测试

```bash
mvn test -Dspring.profiles.active=demo
```

Demo profile 使用 H2 内存库，适合 CI 与本地快速验证。

## 💡 使用示例

### 1. 使用 Selenium 自动化

```java
@Autowired
private SeleniumService seleniumService;

// 打开网页
seleniumService.openUrl("https://www.example.com");

// 查找元素并操作
WebElement btn = seleniumService.findElementById("submit-btn");
seleniumService.click(btn);

WebElement input = seleniumService.findElementByCssSelector("input[name=username]");
seleniumService.inputText(input, "testuser");

// 获取页面信息
String title = seleniumService.getTitle();
```

### 2. 使用工具类

```java
// 日期格式化
String dateStr = DateUtil.format(LocalDateTime.now(), "yyyy-MM-dd HH:mm:ss");

// JSON 处理
String json = JsonUtil.toJsonString(user);
User user = JsonUtil.parseObject(json, User.class);

// Excel 读取
List<List<String>> data = ExcelUtil.readExcel("data.xlsx");

// HTTP 请求
String response = HttpUtil.get("https://api.example.com/data");
```

### 3. 操作日志记录

在方法上添加 `@Log` 注解即可自动记录操作日志：

```java
@Log(module = "用户管理", operateType = "INSERT")
public void createUser(User user) {
    // 业务逻辑
}
```

### 4. 异常处理

```java
// 抛出业务异常
throw new BusinessException("用户名或密码错误");

// 抛出系统异常
throw new SystemException("数据库连接失败");
```

## 🔧 开发指南

### 添加新功能模块

**方式一（推荐）**：菜单 **开发工具 → 代码生成器**，选表生成 Entity / Mapper / Service / Ctrl / FXML，按集成向导补菜单。

**方式二（手工）**：

1. 在 `entity` 包下创建实体类
2. 在 `mapper` 包下创建 Mapper 接口
3. 在 `service` 包下创建服务接口和实现
4. 在 `ctrl` 包下创建控制器
5. 在 `view` 包下创建视图类
6. 在 `resources/fxml` 下创建 FXML 文件

### 自定义样式

- **推荐**：通过 **帮助 → 主题与外观** 切换亮/暗或自定义配色
- **进阶**：编辑 `css/themes/theme-dark.css` / `theme-light.css`，或修改 `css/bootstrap-style.css` 基础变量

### 打包部署

```bash
# 打包为 JAR
mvn clean package

# 打包为可执行文件（Windows）
mvn javafx:jfxnative
```

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 代码规范

- 遵循 Java 编码规范
- 使用 4 个空格缩进
- 类和方法必须添加 JavaDoc 注释
- 提交前运行 `mvn clean compile` 确保编译通过

## 📄 许可证

本项目采用 [Apache-2.0](LICENSE) 许可证。

## 👥 作者

- **项目维护者** - [MrZhao](https://gitee.com/zhbdream)

## 🙏 致谢

- [Spring Boot](https://spring.io/projects/spring-boot) - 核心框架
- [JavaFX](https://openjfx.io/) - UI 框架
- [MyBatis Plus](https://baomidou.com/) - ORM 框架
- [Selenium](https://www.selenium.dev/) - 浏览器自动化
- [javafx-support](https://gitee.com/westinyang/javafx-boot.git) - JavaFX 与 Spring Boot 集成

## 📞 联系方式

- **Issues**: [Gitee Issues](https://gitee.com/zhbdream/javafx-boot-scaffold/issues)
- **邮箱**: mrzhaopro@qq.com

---

<div align="center">

**如果这个项目对你有帮助，请给个 ⭐ Star 支持一下！**

Made with ❤️ by JavaFX Boot Scaffold Team

</div>

