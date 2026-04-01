# 医院实时缴费展示系统 - Linux服务器部署指南

## 目录

1. [环境准备](#1-环境准备)
2. [数据库配置](#2-数据库配置)
3. [后端部署](#3-后端部署)
4. [前端部署](#4-前端部署)
5. [Nginx配置](#5-nginx配置)
6. [服务启动和运维](#6-服务启动和运维)
7. [常见问题](#7-常见问题)

---

## 1. 环境准备

### 1.1 系统要求

- **操作系统**: CentOS 7+ / Ubuntu 18.04+ / Debian 10+
- **内存**: 至少 4GB RAM
- **磁盘**: 至少 20GB 可用空间
- **网络**: 内网环境，确保服务器之间可以互相访问

### 1.2 安装基础软件

#### 1.2.1 更新系统包

```bash
# CentOS/RHEL
sudo yum update -y

# Ubuntu/Debian
sudo apt update && sudo apt upgrade -y
```

#### 1.2.2 安装Java 17

```bash
# CentOS/RHEL
sudo yum install -y java-17-openjdk java-17-openjdk-devel

# Ubuntu/Debian
sudo apt install -y openjdk-17-jdk

# 验证安装
java -version
```

#### 1.2.3 安装Maven

```bash
# CentOS/RHEL
sudo yum install -y maven

# Ubuntu/Debian
sudo apt install -y maven

# 验证安装
mvn -version
```

#### 1.2.4 安装Node.js 18+

```bash
# 使用NodeSource仓库安装
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install -y nodejs

# 验证安装
node -v
npm -v
```

#### 1.2.5 安装MySQL 5.7

```bash
# CentOS/RHEL
sudo yum install -y mysql-server

# Ubuntu/Debian
sudo apt install -y mysql-server

# 启动MySQL服务
sudo systemctl start mysqld
sudo systemctl enable mysqld

# 获取临时密码
sudo grep 'temporary password' /var/log/mysqld.log
```

#### 1.2.6 安装Redis

```bash
# CentOS/RHEL
sudo yum install -y redis

# Ubuntu/Debian
sudo apt install -y redis-server

# 启动Redis服务
sudo systemctl start redis
sudo systemctl enable redis

# 验证安装
redis-cli ping
# 应该返回 PONG
```

#### 1.2.7 安装Nginx

```bash
# CentOS/RHEL
sudo yum install -y nginx

# Ubuntu/Debian
sudo apt install -y nginx

# 启动Nginx服务
sudo systemctl start nginx
sudo systemctl enable nginx

# 验证安装
nginx -v
```

### 1.3 创建部署目录

```bash
# 创建项目根目录
sudo mkdir -p /opt/payment-system

# 创建后端目录
sudo mkdir -p /opt/payment-system/backend

# 创建前端目录
sudo mkdir -p /opt/payment-system/frontend

# 创建日志目录
sudo mkdir -p /var/log/payment-system

# 设置权限
sudo chown -R $USER:$USER /opt/payment-system
sudo chown -R $USER:$USER /var/log/payment-system
```

### 1.4 配置防火墙

```bash
# 开放HTTP端口
sudo firewall-cmd --permanent --add-port=80/tcp

# 开放HTTPS端口
sudo firewall-cmd --permanent --add-port=443/tcp

# 开放后端API端口（如果需要直接访问）
sudo firewall-cmd --permanent --add-port=8080/tcp

# 重载防火墙规则
sudo firewall-cmd --reload

# 查看防火墙状态
sudo firewall-cmd --list-all
```

---

## 2. 数据库配置

### 2.1 初始化MySQL

```bash
# 登录MySQL（首次使用临时密码）
mysql -u root -p

# 修改root密码
ALTER USER 'root'@'localhost' IDENTIFIED BY 'your_secure_password';

# 创建数据库
CREATE DATABASE payment_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 创建应用用户
CREATE USER 'payment'@'%' IDENTIFIED BY 'your_secure_password';

# 授权
GRANT ALL PRIVILEGES ON payment_system.* TO 'payment'@'%';

# 刷新权限
FLUSH PRIVILEGES;

# 退出MySQL
EXIT;
```

### 2.2 导入数据库脚本

```bash
# 将数据库脚本上传到服务器
# 假设脚本文件为 payment_system.sql

# 导入数据库
mysql -u payment -p payment_system < payment_system.sql

# 验证导入
mysql -u payment -p -e "USE payment_system; SHOW TABLES;"
```

### 2.3 配置MySQL远程访问

```bash
# 编辑MySQL配置文件
sudo vi /etc/my.cnf

# 添加或修改以下配置
[mysqld]
bind-address = 0.0.0.0
max_connections = 200
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci

# 重启MySQL服务
sudo systemctl restart mysqld
```

---

## 3. 后端部署

### 3.1 上传后端代码

```bash
# 方式1: 使用scp上传
scp -r /path/to/backend user@server-ip:/opt/payment-system/

# 方式2: 使用git克隆
cd /opt/payment-system
git clone <your-repo-url> backend
```

### 3.2 修改配置文件

```bash
# 进入后端目录
cd /opt/payment-system/backend

# 编辑配置文件
vi src/main/resources/application.yml
```

修改以下配置项：

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  application:
    name: payment-system
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/payment_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
    username: payment
    password: your_secure_password
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
    timeout: 10000ms
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.hospital.payment.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

pagehelper:
  helper-dialect: mysql
  reasonable: true
  support-methods-arguments: true
  params: count=countSql

logging:
  level:
    com.hospital.payment: info
    org.springframework.security: warn
  file:
    name: /var/log/payment-system/application.log
    max-size: 100MB
    max-history: 30

jwt:
  secret: your_jwt_secret_key_minimum_512_bits_length
  expiration: 86400000

login:
  max-retry: 5
  lock-time: 1800000
  limit-count: 10
  limit-time: 60

display:
  port: 8080

message:
  log:
    dir: /var/log/payment-system

window:
  check:
    timeout: 3000
    retry-count: 2
    retry-interval: 1000
```

### 3.3 打包后端应用

```bash
# 进入后端目录
cd /opt/payment-system/backend

# 清理并打包（跳过测试）
mvn clean package -DskipTests

# 打包完成后，jar文件位于 target/payment-system-1.0.0.jar
```

### 3.4 创建systemd服务

```bash
# 创建服务文件
sudo vi /etc/systemd/system/payment-backend.service
```

添加以下内容：

```ini
[Unit]
Description=Payment System Backend Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=payment
Group=payment
WorkingDirectory=/opt/payment-system/backend
ExecStart=/usr/bin/java -jar /opt/payment-system/backend/target/payment-system-1.0.0.jar
ExecStop=/bin/kill -15 $MAINPID
Restart=on-failure
RestartSec=10
StandardOutput=append:/var/log/payment-system/backend.log
StandardError=append:/var/log/payment-system/backend-error.log

[Install]
WantedBy=multi-user.target
```

创建应用用户：

```bash
# 创建应用用户
sudo useradd -r -s /bin/false payment

# 设置目录权限
sudo chown -R payment:payment /opt/payment-system/backend
sudo chown -R payment:payment /var/log/payment-system
```

### 3.5 启动后端服务

```bash
# 重载systemd配置
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start payment-backend

# 设置开机自启
sudo systemctl enable payment-backend

# 查看服务状态
sudo systemctl status payment-backend

# 查看服务日志
sudo journalctl -u payment-backend -f
```

---

## 4. 前端部署

### 4.1 上传前端代码

```bash
# 方式1: 使用scp上传
scp -r /path/to/frontend user@server-ip:/opt/payment-system/

# 方式2: 使用git克隆
cd /opt/payment-system
git clone <your-repo-url> frontend
```

### 4.2 修改API配置

```bash
# 进入前端目录
cd /opt/payment-system/frontend

# 编辑vite配置文件
vi vite.config.js
```

修改代理配置：

```javascript
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    host: '0.0.0.0',
    proxy: {
      '/api': {
        target: 'http://localhost:8080/api',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
```

### 4.3 安装依赖并构建

```bash
# 进入前端目录
cd /opt/payment-system/frontend

# 安装依赖
npm install

# 构建生产版本
npm run build

# 构建完成后，dist目录包含所有静态文件
```

### 4.4 配置Nginx托管前端

```bash
# 创建Nginx配置文件
sudo vi /etc/nginx/conf.d/payment-system.conf
```

添加以下配置：

```nginx
server {
    listen 80;
    server_name your-server-ip;

    # 前端静态文件
    location / {
        root /opt/payment-system/frontend/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # 后端API代理
    location /api {
        proxy_pass http://localhost:8080/api;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        root /opt/payment-system/frontend/dist;
        expires 7d;
        add_header Cache-Control "public, immutable";
    }

    # 日志配置
    access_log /var/log/nginx/payment-system-access.log;
    error_log /var/log/nginx/payment-system-error.log;
}
```

### 4.5 设置文件权限

```bash
# 设置前端目录权限
sudo chown -R nginx:nginx /opt/payment-system/frontend/dist
sudo chmod -R 755 /opt/payment-system/frontend/dist

# 设置日志目录权限
sudo chown -R nginx:nginx /var/log/nginx
```

---

## 5. Nginx配置

### 5.1 主配置优化

```bash
# 编辑Nginx主配置
sudo vi /etc/nginx/nginx.conf
```

优化以下配置：

```nginx
user nginx;
worker_processes auto;
error_log /var/log/nginx/error.log warn;
pid /var/run/nginx.pid;

events {
    worker_connections 1024;
    use epoll;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    log_format main '$remote_addr - $remote_user [$time_local] "$request" '
                    '$status $body_bytes_sent "$http_referer" '
                    '"$http_user_agent" "$http_x_forwarded_for"';

    access_log /var/log/nginx/access.log main;

    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;
    client_max_body_size 50M;

    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_types text/plain text/css text/xml text/javascript 
               application/json application/javascript application/xml+rss 
               application/rss+xml font/truetype font/opentype 
               application/vnd.ms-fontobject image/svg+xml;

    # 包含站点配置
    include /etc/nginx/conf.d/*.conf;
}
```

### 5.2 测试并重启Nginx

```bash
# 测试配置文件语法
sudo nginx -t

# 如果测试通过，重启Nginx
sudo systemctl restart nginx

# 设置开机自启
sudo systemctl enable nginx

# 查看Nginx状态
sudo systemctl status nginx

# 查看Nginx日志
sudo tail -f /var/log/nginx/payment-system-access.log
```

---

## 6. 服务启动和运维

### 6.1 启动所有服务

```bash
# 启动MySQL
sudo systemctl start mysqld
sudo systemctl enable mysqld

# 启动Redis
sudo systemctl start redis
sudo systemctl enable redis

# 启动后端服务
sudo systemctl start payment-backend
sudo systemctl enable payment-backend

# 启动Nginx
sudo systemctl start nginx
sudo systemctl enable nginx
```

### 6.2 查看所有服务状态

```bash
# 查看MySQL状态
sudo systemctl status mysqld

# 查看Redis状态
sudo systemctl status redis

# 查看后端服务状态
sudo systemctl status payment-backend

# 查看Nginx状态
sudo systemctl status nginx
```

### 6.3 服务管理命令

#### 6.3.1 后端服务管理

```bash
# 启动后端服务
sudo systemctl start payment-backend

# 停止后端服务
sudo systemctl stop payment-backend

# 重启后端服务
sudo systemctl restart payment-backend

# 查看后端服务状态
sudo systemctl status payment-backend

# 查看后端服务日志
sudo journalctl -u payment-backend -f

# 查看应用日志
sudo tail -f /var/log/payment-system/application.log
```

#### 6.3.2 Nginx服务管理

```bash
# 启动Nginx
sudo systemctl start nginx

# 停止Nginx
sudo systemctl stop nginx

# 重启Nginx
sudo systemctl restart nginx

# 重新加载配置（不中断服务）
sudo systemctl reload nginx

# 查看Nginx状态
sudo systemctl status nginx

# 查看Nginx访问日志
sudo tail -f /var/log/nginx/payment-system-access.log

# 查看Nginx错误日志
sudo tail -f /var/log/nginx/payment-system-error.log
```

### 6.4 日志管理

#### 6.4.1 日志轮转配置

```bash
# 创建日志轮转配置
sudo vi /etc/logrotate.d/payment-system
```

添加以下内容：

```
/var/log/payment-system/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 0644 payment payment
}

/var/log/nginx/payment-system-*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 0644 nginx nginx
}
```

#### 6.4.2 手动清理日志

```bash
# 清理30天前的日志
sudo find /var/log/payment-system -name "*.log" -mtime +30 -delete
sudo find /var/log/nginx -name "payment-system-*.log" -mtime +30 -delete
```

### 6.5 数据库备份

#### 6.5.1 创建备份脚本

```bash
# 创建备份脚本
sudo vi /opt/backup-payment-db.sh
```

添加以下内容：

```bash
#!/bin/bash

# 备份配置
BACKUP_DIR="/opt/backup/payment-system"
DB_NAME="payment_system"
DB_USER="payment"
DB_PASS="your_secure_password"
DATE=$(date +%Y%m%d_%H%M%S)

# 创建备份目录
mkdir -p $BACKUP_DIR

# 执行备份
mysqldump -u $DB_USER -p$DB_PASS $DB_NAME | gzip > $BACKUP_DIR/payment_system_$DATE.sql.gz

# 删除7天前的备份
find $BACKUP_DIR -name "payment_system_*.sql.gz" -mtime +7 -delete

echo "Backup completed: payment_system_$DATE.sql.gz"
```

设置执行权限：

```bash
sudo chmod +x /opt/backup-payment-db.sh
```

#### 6.5.2 配置定时备份

```bash
# 编辑crontab
crontab -e

# 添加每天凌晨2点执行备份
0 2 * * * /opt/backup-payment-db.sh >> /var/log/payment-system/backup.log 2>&1
```

### 6.6 监控和告警

#### 6.6.1 创建监控脚本

```bash
# 创建监控脚本
sudo vi /opt/monitor-services.sh
```

添加以下内容：

```bash
#!/bin/bash

# 服务列表
SERVICES=("mysqld" "redis" "payment-backend" "nginx")

# 检查服务状态
for service in "${SERVICES[@]}"; do
    if ! systemctl is-active --quiet $service; then
        echo "[$(date)] Service $service is not running!" >> /var/log/payment-system/monitor.log
        
        # 尝试重启服务
        systemctl restart $service
        
        # 发送告警邮件（需要配置邮件服务）
        # echo "Service $service restarted" | mail -s "Service Alert" admin@example.com
    fi
done
```

设置执行权限：

```bash
sudo chmod +x /opt/monitor-services.sh
```

#### 6.6.2 配置定时监控

```bash
# 编辑crontab
crontab -e

# 添加每5分钟检查一次
*/5 * * * * /opt/monitor-services.sh
```

---

## 7. 常见问题

### 7.1 后端服务无法启动

**问题**: 后端服务启动失败

**解决方案**:

```bash
# 查看详细日志
sudo journalctl -u payment-backend -n 50

# 常见原因：
# 1. 端口被占用
sudo netstat -tlnp | grep 8080
sudo kill -9 <pid>

# 2. 数据库连接失败
mysql -u payment -p -h localhost
# 检查数据库用户权限和密码

# 3. Redis连接失败
redis-cli ping
# 检查Redis服务状态

# 4. 文件权限问题
sudo chown -R payment:payment /opt/payment-system/backend
sudo chmod -R 755 /opt/payment-system/backend
```

### 7.2 前端页面无法访问

**问题**: 访问服务器IP显示404或502错误

**解决方案**:

```bash
# 1. 检查Nginx配置
sudo nginx -t

# 2. 检查前端文件是否存在
ls -la /opt/payment-system/frontend/dist

# 3. 检查Nginx服务状态
sudo systemctl status nginx

# 4. 检查防火墙
sudo firewall-cmd --list-all

# 5. 查看Nginx错误日志
sudo tail -50 /var/log/nginx/payment-system-error.log
```

### 7.3 API请求失败

**问题**: 前端调用后端API失败

**解决方案**:

```bash
# 1. 检查后端服务状态
sudo systemctl status payment-backend

# 2. 检查后端日志
sudo tail -50 /var/log/payment-system/application.log

# 3. 测试API接口
curl http://localhost:8080/api/windows

# 4. 检查Nginx代理配置
sudo vi /etc/nginx/conf.d/payment-system.conf
# 确认 /api 代理配置正确
```

### 7.4 数据库连接失败

**问题**: 后端无法连接到MySQL

**解决方案**:

```bash
# 1. 检查MySQL服务状态
sudo systemctl status mysqld

# 2. 测试数据库连接
mysql -u payment -p -h localhost

# 3. 检查MySQL配置
sudo vi /etc/my.cnf
# 确认 bind-address = 0.0.0.0

# 4. 检查防火墙
sudo firewall-cmd --list-all
# 确认3306端口已开放

# 5. 重启MySQL服务
sudo systemctl restart mysqld
```

### 7.5 窗口在线状态检测失败

**问题**: ping检测窗口IP失败

**解决方案**:

```bash
# 1. 测试ping命令
ping -c 1 -W 3 <window-ip>

# 2. 检查网络连通性
traceroute <window-ip>

# 3. 检查防火墙规则
sudo firewall-cmd --list-all

# 4. 查看后端日志
sudo tail -50 /var/log/payment-system/application.log | grep ping

# 5. 检查ping配置
# 查看 application.yml 中的 window.check 配置
```

### 7.6 性能优化建议

#### 6.6.1 MySQL优化

```sql
-- 查看当前连接数
SHOW STATUS LIKE 'Threads_connected';

-- 查看最大连接数
SHOW VARIABLES LIKE 'max_connections';

-- 优化建议：根据服务器配置调整
SET GLOBAL max_connections = 200;
```

#### 6.6.2 Redis优化

```bash
# 编辑Redis配置
sudo vi /etc/redis.conf

# 优化配置
maxmemory 256mb
maxmemory-policy allkeys-lru
save 900 1
save 300 10
save 60 10000

# 重启Redis
sudo systemctl restart redis
```

#### 6.6.3 JVM优化

```bash
# 编辑systemd服务文件
sudo vi /etc/systemd/system/payment-backend.service

# 修改ExecStart行，添加JVM参数
ExecStart=/usr/bin/java -Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -jar /opt/payment-system/backend/target/payment-system-1.0.0.jar

# 重载配置并重启服务
sudo systemctl daemon-reload
sudo systemctl restart payment-backend
```

---

## 8. 附录

### 8.1 默认端口列表

| 服务 | 端口 | 协议 | 说明 |
|------|------|------|------|
| Nginx | 80 | HTTP | 前端访问 |
| Nginx | 443 | HTTPS | 前端访问（可选）|
| 后端API | 8080 | HTTP | 后端API |
| MySQL | 3306 | TCP | 数据库 |
| Redis | 6379 | TCP | 缓存 |

### 8.2 默认账号密码

| 组件 | 用户名 | 默认密码 | 说明 |
|------|--------|-----------|------|
| MySQL | root | (首次登录查看日志) | 需立即修改 |
| MySQL | payment | your_secure_password | 应用数据库用户 |
| Redis | - | - | 默认无密码 |
| 系统管理员 | admin | admin123 | 首次登录需修改 |

### 8.3 重要文件路径

| 文件/目录 | 路径 | 说明 |
|-----------|------|------|
| 后端代码 | /opt/payment-system/backend | 后端源码 |
| 前端代码 | /opt/payment-system/frontend | 前端源码 |
| 前端构建 | /opt/payment-system/frontend/dist | 前端静态文件 |
| 应用日志 | /var/log/payment-system | 应用日志目录 |
| Nginx配置 | /etc/nginx/conf.d/payment-system.conf | Nginx站点配置 |
| Systemd服务 | /etc/systemd/system/payment-backend.service | 后端服务配置 |
| 数据库备份 | /opt/backup/payment-system | 数据库备份目录 |

### 8.4 联系方式

如有问题，请联系：
- 技术支持: support@example.com
- 紧急联系: +86-xxx-xxxx-xxxx

---

**文档版本**: v1.0  
**最后更新**: 2026-02-04  
**适用版本**: payment-system v1.0.0
