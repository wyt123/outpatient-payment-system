# 医院实时缴费展示系统

## 项目简介

医院实时缴费展示系统是一个基于Spring Boot 3 + Vue 3的医院缴费管理后台系统，提供实时缴费数据展示、窗口管理、缴退费管理、预约管理等功能。系统采用响应式设计，界面美观，操作便捷，支持多种设备访问。

## 技术栈

### 后端
- Spring Boot 3
- Java 17
- MyBatis
- MySQL 8
- Redis
- JWT
- Maven

### 前端
- Vue 3
- Element Plus
- Axios
- Vite
- Pinia
- Vue Router

## 项目结构

```
payment/
├── backend/                    # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/hospital/payment/
│   │       │   ├── config/     # 配置类
│   │       │   ├── controller/ # 控制器
│   │       │   ├── dto/        # 数据传输对象
│   │       │   ├── entity/     # 实体类
│   │       │   ├── exception/  # 异常处理
│   │       │   ├── interceptor/ # 拦截器
│   │       │   ├── mapper/     # MyBatis映射器
│   │       │   ├── service/    # 服务层
│   │       │   └── util/       # 工具类
│   │       └── resources/
│   │           ├── mapper/     # MyBatis XML映射文件
│   │           ├── db/         # 数据库脚本
│   │           └── application.yml # 配置文件
│   └── pom.xml                 # Maven配置
└── frontend/                   # 前端项目
    ├── src/
    │   ├── api/                # API接口
    │   ├── assets/             # 静态资源
    │   ├── components/         # 组件
    │   ├── layout/             # 布局组件
    │   ├── router/             # 路由配置
    │   ├── utils/              # 工具函数
    │   ├── views/              # 页面
    │   ├── App.vue             # 根组件
    │   └── main.js             # 入口文件
    ├── index.html              # HTML模板
    ├── package.json            # 依赖配置
    └── vite.config.js          # Vite配置
```

## 环境要求

- JDK 17+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

## 安装与运行

### 后端

1. 创建数据库
```sql
CREATE DATABASE payment_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行数据库脚本
```bash
mysql -u root -p payment_system < backend/src/main/resources/db/V1__Create_tables.sql
```

3. 修改配置文件
编辑 `backend/src/main/resources/application.yml`，修改数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/payment_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: your_username
    password: your_password
```

4. 启动后端服务
```bash
cd backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端

1. 安装依赖
```bash
cd frontend
npm install
```

2. 启动开发服务器
```bash
npm run dev
```

前端服务将在 http://localhost:3000 启动

## 默认账户

- 用户名: admin
- 密码: admin123

## 功能特性

### 核心功能
- 实时缴费数据展示
- 窗口管理与监控
- 缴退费管理
- 预约管理（包含预约项目、预约地点、预约时间、注意事项等详情展示）
- 用户权限管理

### 登录功能
- 用户名密码登录
- 记住我功能
- 密码显示/隐藏
- 登录失败次数限制
- 账户锁定机制
- 登录频率限制

### 安全特性
- JWT Token认证
- MD5密码加密
- 请求拦截器
- 统一异常处理
- 敏感信息脱敏

### 界面特性
- 响应式设计
- 美观的UI界面
- 医院主题风格
- 实时数据展示
- 优化的表格布局

## API接口

### 登录接口
- URL: POST /api/auth/login
- 参数: 
  ```json
  {
    "username": "admin",
    "password": "md5加密后的密码",
    "rememberMe": false
  }
  ```
- 返回:
  ```json
  {
    "code": 200,
    "message": "登录成功",
    "data": {
      "token": "JWT Token",
      "username": "admin",
      "realName": "管理员"
    }
  }
  ```

### 登出接口
- URL: POST /api/auth/logout
- 请求头: Authorization: Bearer {token}
- 返回:
  ```json
  {
    "code": 200,
    "message": "登出成功"
  }
  ```

## 开发注意事项

1. 密码在前端使用MD5加密后再传输到后端
2. 所有API请求都需要在请求头中携带JWT Token（除了登录接口）
3. 登录失败5次后账户将被锁定30分钟
4. 同一IP地址在60秒内最多允许10次登录请求

## 部署说明

### 后端部署
1. 打包项目
```bash
cd backend
mvn clean package
```

2. 运行jar包
```bash
java -jar target/payment-system-1.0.0.jar
```

### 前端部署
1. 构建项目
```bash
cd frontend
npm run build
```

2. 将dist目录下的文件部署到Web服务器

## 联系方式

如有问题，请联系开发团队。