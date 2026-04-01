# 门诊窗口患者缴查交互软件系统

## 项目简介

门诊窗口患者缴查交互软件系统是一个基于Spring Boot和Vue.js的医院收费管理系统，提供患者预约管理、缴退费管理、用户管理等功能。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.x
- MySQL 8.0
- Redis 7.0
- Docker

### 前端
- Vue 3
- Element Plus
- Vite
- TypeScript

## 功能模块

| 模块 | 功能描述 |
|------|---------|
| 认证模块 | 用户登录、权限验证、角色管理 |
| 仪表盘模块 | 数据统计、业务量统计、图表展示 |
| 预约管理模块 | 预约列表、预约详情、预约状态管理 |
| 缴退费管理模块 | 缴费记录、退费记录、缴退费导出 |
| 用户管理模块 | 用户列表、用户详情、用户增删改查 |
| 窗口管理模块 | 窗口列表、窗口状态、窗口配置 |
| 系统管理模块 | 系统配置、日志管理、数据备份 |

## 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+
- Docker 24.0+

### 后端启动

```bash
cd backend
mvn clean package
java -jar target/payment-system-1.0.0.jar
```

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

### Docker部署

```bash
docker-compose up -d
```

## 项目结构

```
payment/
├── backend/           # 后端代码
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/          # 前端代码
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── views/
│   │   └── main.ts
│   ├── package.json
│   └── vite.config.ts
├── docs/             # 项目文档
│   ├── 项目测试报告.md
│   ├── 项目试运行报告.md
│   └── 项目功能总结.md
└── docker-compose.yml
```

## 文档

- [项目测试报告](docs/项目测试报告.md)
- [项目试运行报告](docs/项目试运行报告.md)
- [项目功能总结](docs/项目功能总结.md)

## 许可证

MIT License
