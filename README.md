# 设备智能监管平台（华夏云智能监控服务管理平台）

前后端分离的设备智能监管管理平台，覆盖机房、设备、资产、工单、员工、字典等业务模块，内置 RBAC 权限控制、操作日志、Druid 数据监控与 Knife4j 在线接口文档。

## 技术栈

| 端 | 主要技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2、Spring Security、JWT、MyBatis-Plus、MySQL、Druid、Knife4j、阿里云语音通知 |
| 前端 | Vue 3、Vite 5、Pinia、Vue Router、Axios、Layui 样式 |

## 项目结构

```text
.
├── doc/                  # 项目文档
│   ├── 开发业务文档说明.pdf
│   ├── 接口文档导出V2.0.pdf
│   └── 接口文档导出V2.0.md
├── portal-server/        # 后端服务（Spring Boot）
│   ├── pom.xml
│   ├── start.ps1         # Windows 本地启动脚本
│   └── src/main/resources/application.yml
├── portal-web/           # 前端工程（Vue 3 + Vite）
└── portal.sql            # 数据库初始化脚本（含表结构与演示数据）
```

## 功能模块

- **系统设置**：用户管理、角色管理、菜单管理、权限管理、修改密码、操作日志、数据监控（Druid）
- **机房管理**：机房区域、机房信息、机房预警、告警配置与记录、设备管理、机房环境模拟
- **工单管理**：故障上报、待办管理
- **资产管理**：资产信息管理、资产使用管理
- **员工管理**：部门管理、配置部门员工
- **字典管理**：资产类型/状态、设备品牌/状态、机房区域、工单状态、性别、日志行为等维护
- **告警通知**：基于阿里云语音（SingleCallByTts）的语音电话告警，可配置开关与模板

## 环境要求

- JDK 17
- Maven 3.9+（或使用本机已安装的 Maven）
- Node.js 18+
- MySQL 5.7 / 8.x

## 快速开始

### 1. 初始化数据库

创建数据库并导入脚本：

```sql
CREATE DATABASE portal DEFAULT CHARACTER SET utf8mb4;
```

```bash
mysql -uroot -p portal < portal.sql
```

Windows 下也可以直接使用 Navicat 等工具新建 `portal` 库并导入 `portal.sql`。

### 2. 启动后端

按本机环境修改 [application.yml](portal-server/src/main/resources/application.yml) 中的数据库连接信息（默认 `localhost:33066/portal`，账号 `root`，密码 `123456`）：

```bash
cd portal-server
mvn spring-boot:run
```

启动后默认端口为 `8080`：

- 接口地址：http://localhost:8080/api
- 在线接口文档（Knife4j）：http://localhost:8080/doc.html
- Druid 数据监控：http://localhost:8080/druid（账号 `admin` / 密码 `admin`）

Windows 下也可直接运行 `portal-server/start.ps1`（脚本会自动定位本机 JDK 17 与 Maven）。

### 3. 启动前端

```bash
cd portal-web
npm install
npm run dev
```

访问 http://localhost:5173 。开发服务器已配置代理：`/api`、`/druid`、`/public` 均转发至 `http://localhost:8080`。

### 默认账号

| 账号 | 密码 | 说明 |
| --- | --- | --- |
| admin | 123456 | 超级管理员 |
| test | 123456 | 测试权限账号 |

## 接口文档

- 在线文档（启动后端后）：http://localhost:8080/doc.html
- OpenAPI JSON：http://localhost:8080/v3/api-docs
- 离线文档：[接口文档导出V2.0.md](doc/接口文档导出V2.0.md)、[接口文档导出V2.0.pdf](doc/接口文档导出V2.0.pdf)

除登录接口外，所有接口请求头需携带 `Authorization: Bearer {token}`；业务统一返回 `code === 200` 表示成功。

## 文档目录

| 文档 | 说明 |
| --- | --- |
| [开发业务文档说明.pdf](doc/开发业务文档说明.pdf) | 项目业务说明文档 |
| [接口文档导出V2.0.pdf](doc/接口文档导出V2.0.pdf) | 接口文档 PDF 版 |
| [接口文档导出V2.0.md](doc/接口文档导出V2.0.md) | 接口文档 Markdown 版（含前端实际请求字段说明） |

## 常见配置

- **告警语音通知**：`application.yml` 中 `aliyun.voice.enabled` 默认为 `false`（模拟拨打，便于本地联调），开启前需配置阿里云 AccessKey、TTS 模板等。
- **文件上传目录**：默认上传至 `portal-server/public/`，通过 `/public/**` 访问，可在 `application.yml` 的 `app.upload-dir` 修改。
- **前端跳转地址**：登录失效时的跳转地址在 `application.yml` 的 `app.frontend-login-url` / `app.frontend-home-url` 中配置。

## 许可证

本项目采用 [MITNC-1.0 许可证](LICENSE)（MIT + NO CLAUDE）。Copyright © 2026 qzh200。
