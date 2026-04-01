# Docker 部署完整指南

本文档提供详细的分步操作指南，指导如何将项目打包为Docker镜像，传输到CentOS 7服务器，并在服务器上正确运行。

## 目录

1. [本地环境准备](#1-本地环境准备)
2. [镜像构建](#2-镜像构建)
3. [镜像传输](#3-镜像传输)
4. [服务器环境准备](#4-服务器环境准备)
5. [容器运行](#5-容器运行)
6. [后端日志管理](#6-后端日志管理)
7. [MySQL数据持久化](#7-mysql数据持久化)
8. [验证步骤](#8-验证步骤)
9. [常见问题排查](#9-常见问题排查)

---

## 1. 本地环境准备

### 1.1 确认Docker已安装并运行

在本地Windows系统上检查Docker是否已安装并运行：

```powershell
# 检查Docker版本
docker --version

# 检查Docker服务状态
docker info

# 测试Docker是否正常工作
docker run hello-world
```

如果Docker未安装，请从 [Docker官网](https://www.docker.com/products/docker-desktop) 下载并安装Docker Desktop for Windows。

### 1.2 检查项目代码完整性

确保项目代码已准备就绪，检查以下关键文件是否存在：

```powershell
# 检查后端项目结构
Test-Path "backend\pom.xml"
Test-Path "backend\src\main\java\com\hospital\payment\PaymentSystemApplication.java"

# 检查前端项目结构
Test-Path "frontend\package.json"
Test-Path "frontend\src\main.js"

# 检查Docker相关文件
Test-Path "backend\Dockerfile"
Test-Path "frontend\Dockerfile"
Test-Path "docker-compose.yml"
Test-Path "scripts\init-mysql.sql"
```

### 1.3 配置项目参数

根据实际需求修改配置文件：

```powershell
# 编辑生产环境配置
notepad backend\src\main\resources\application-prod.yml

# 编辑docker-compose.yml（如需修改端口、密码等）
notepad docker-compose.yml
```

主要配置项：
- 数据库密码：`MYSQL_ROOT_PASSWORD`、`MYSQL_PASSWORD`
- Redis密码：`redis123456`
- 端口映射：根据服务器实际情况调整
- JVM参数：`JAVA_OPTS`

### 1.4 验证本地构建环境

确保本地构建工具可用：

```powershell
# 检查Maven版本（需要Maven 4.0+）
mvn --version

# 检查Node.js版本（需要Node.js 20+）
node --version
npm --version
```

---

## 2. 镜像构建

### 2.1 Dockerfile详解

#### 后端Dockerfile (backend/Dockerfile)

```dockerfile
# 多阶段构建：构建阶段
FROM maven:3.9.5-eclipse-temurin-17 AS builder

# 设置工作目录
WORKDIR /app

# 复制pom.xml并下载依赖（利用Docker缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 运行阶段
FROM eclipse-temurin:17-jre-alpine

# 安装必要的工具
RUN apk add --no-cache tzdata curl

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建应用用户
RUN addgroup -S spring && adduser -S spring -G spring

# 创建日志目录
RUN mkdir -p /app/logs && chown -R spring:spring /app

# 设置工作目录
WORKDIR /app

# 从构建阶段复制jar包
COPY --from=builder /app/target/payment-system-1.0.0.jar app.jar

# 切换到应用用户
USER spring

# 暴露端口
EXPOSE 8080

# JVM参数
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC"

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

**关键说明：**
- 使用多阶段构建减小镜像体积
- 基础镜像选择：`eclipse-temurin:17-jre-alpine`（轻量级JRE）
- 时区设置：`Asia/Shanghai`
- 安全性：使用非root用户运行

#### 前端Dockerfile (frontend/Dockerfile)

```dockerfile
# 多阶段构建：构建阶段
FROM node:20-alpine AS builder

# 设置工作目录
WORKDIR /app

# 复制package.json和package-lock.json
COPY package*.json ./

# 安装依赖
RUN npm ci

# 复制源代码
COPY . .

# 构建应用
RUN npm run build

# 运行阶段
FROM nginx:alpine

# 安装必要的工具
RUN apk add --no-cache tzdata curl

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 复制自定义nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 从构建阶段复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 创建日志目录
RUN mkdir -p /var/log/nginx && \
  chown -R nginx:nginx /var/log/nginx && \
  chown -R nginx:nginx /usr/share/nginx/html

# 暴露端口
EXPOSE 80

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=10s --retries=3 \
  CMD curl -f http://localhost/ || exit 1

# 启动nginx
CMD ["nginx", "-g", "daemon off;"]
```

**关键说明：**
- 使用Node.js 20作为构建环境
- 使用Nginx alpine镜像作为运行环境
- 静态文件托管：`/usr/share/nginx/html`
- API代理：通过nginx配置转发到后端

### 2.2 构建后端镜像

```powershell
# 进入后端目录
cd backend

# 构建后端Docker镜像
docker build -t payment-backend:1.0.0 .

# 查看构建的镜像
docker images | Select-String payment-backend
```

**构建参数说明：**
- `-t payment-backend:1.0.0`：指定镜像名称和标签
- `.`：使用当前目录的Dockerfile

### 2.3 构建前端镜像

```powershell
# 进入前端目录
cd ..\frontend

# 构建前端Docker镜像
docker build -t payment-frontend:1.0.0 .

# 查看构建的镜像
docker images | Select-String payment-frontend
```

### 2.4 验证镜像构建

```powershell
# 查看所有构建的镜像
docker images

# 检查镜像详细信息
docker inspect payment-backend:1.0.0
docker inspect payment-frontend:1.0.0

# 测试运行后端镜像（可选）
docker run --rm -p 8080:8080 payment-backend:1.0.0

# 测试运行前端镜像（可选）
docker run --rm -p 80:80 payment-frontend:1.0.0
```

---

## 3. 镜像传输

### 3.1 导出Docker镜像

将构建好的镜像导出为tar文件：

```powershell
# 导出后端镜像
docker save -o payment-backend-1.0.0.tar payment-backend:1.0.0

# 导出前端镜像
docker save -o payment-frontend-1.0.0.tar payment-frontend:1.0.0

# 查看导出的文件
Get-ChildItem -Filter *.tar
```

**文件大小参考：**
- payment-backend-1.0.0.tar：约300-500MB
- payment-frontend-1.0.0.tar：约50-100MB

### 3.2 准备部署文件包

创建完整的部署文件包：

```powershell
# 创建部署目录
New-Item -ItemType Directory -Path deployment-package -Force

# 复制镜像文件
Copy-Item payment-backend-1.0.0.tar deployment-package\
Copy-Item payment-frontend-1.0.0.tar deployment-package\

# 复制配置文件
Copy-Item docker-compose.yml deployment-package\
Copy-Item scripts\init-mysql.sql deployment-package\

# 创建部署脚本
@"
# 导入Docker镜像
docker load -i payment-backend-1.0.0.tar
docker load -i payment-frontend-1.0.0.tar

# 启动服务
docker-compose up -d
"@ | Out-File -FilePath deployment-package\deploy.sh -Encoding utf8

# 压缩部署包
Compress-Archive -Path deployment-package\* -DestinationPath payment-deployment.zip

# 查看压缩包大小
Get-ChildItem payment-deployment.zip | Select-Object Name, Length
```

### 3.3 传输到服务器

使用以下任一方式传输文件到CentOS 7服务器：

#### 方式1：使用SCP（推荐）

```powershell
# 使用SCP传输
scp payment-deployment.zip user@your-server-ip:/tmp/

# 如果使用非标准SSH端口
scp -P 2222 payment-deployment.zip user@your-server-ip:/tmp/
```

#### 方式2：使用WinSCP图形界面工具

1. 下载并安装WinSCP
2. 连接到CentOS 7服务器
3. 上传`payment-deployment.zip`到服务器的`/tmp`目录

#### 方式3：使用FTP/SFTP

```powershell
# 使用PowerShell FTP上传
$ftp = "ftp://your-server-ip/payment-deployment.zip"
$user = "username"
$pass = "password"
$localFile = "payment-deployment.zip"
$remoteFile = "/tmp/payment-deployment.zip"

$webclient = New-Object System.Net.WebClient
$webclient.Credentials = New-Object System.Net.NetworkCredential($user, $pass)
$webclient.UploadFile($ftp, $localFile)
```

---

## 4. 服务器环境准备

### 4.1 SSH登录服务器

```bash
# SSH登录到CentOS 7服务器
ssh user@your-server-ip

# 切换到root用户（如需要）
sudo -i
```

### 4.2 检查系统环境

```bash
# 检查操作系统版本
cat /etc/centos-release

# 检查系统架构
uname -m

# 检查可用磁盘空间
df -h

# 检查可用内存
free -h

# 检查端口占用情况
netstat -tuln | grep -E ':(80|8080|3306|6379)'
```

### 4.3 安装Docker

#### 方式1：使用yum在线安装（推荐，如果服务器可访问外网）

```bash
# 更新yum索引
sudo yum update -y

# 安装必要的依赖
sudo yum install -y yum-utils device-mapper-persistent-data lvm2

# 添加Docker仓库
sudo yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo

# 安装Docker CE
sudo yum install -y docker-ce docker-ce-cli containerd.io

# 启动Docker服务
sudo systemctl start docker

# 设置Docker开机自启动
sudo systemctl enable docker

# 验证Docker安装
docker --version
docker run hello-world
```

#### 方式2：离线安装（适用于内网环境）

```bash
# 解压部署包
cd /tmp
unzip payment-deployment.zip
cd deployment-package

# 如果有离线RPM包，安装Docker
sudo yum install -y docker-*.rpm

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker

# 验证安装
docker --version
```

### 4.4 配置Docker

```bash
# 创建Docker配置目录
sudo mkdir -p /etc/docker

# 配置Docker镜像加速（可选，如果可访问国内镜像）
sudo tee /etc/docker/daemon.json <<-'EOF'
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com"
  ],
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "100m",
    "max-file": "3"
  }
}
EOF

# 重启Docker服务
sudo systemctl daemon-reload
sudo systemctl restart docker

# 验证配置
docker info | grep -A 10 "Registry Mirrors"
```

### 4.5 安装Docker Compose

```bash
# 下载Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.23.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose

# 添加执行权限
sudo chmod +x /usr/local/bin/docker-compose

# 创建软链接
sudo ln -s /usr/local/bin/docker-compose /usr/bin/docker-compose

# 验证安装
docker-compose --version
```

**离线安装Docker Compose：**

```bash
# 在有网络的机器上下载
wget https://github.com/docker/compose/releases/download/v2.23.0/docker-compose-Linux-x86_64

# 传输到服务器后
sudo mv docker-compose-Linux-x86_64 /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
docker-compose --version
```

### 4.6 配置防火墙

```bash
# 检查防火墙状态
sudo systemctl status firewalld

# 如果防火墙开启，开放必要端口
sudo firewall-cmd --permanent --add-port=80/tcp
sudo firewall-cmd --permanent --add-port=8080/tcp
sudo firewall-cmd --permanent --add-port=3306/tcp
sudo firewall-cmd --permanent --add-port=6379/tcp

# 重载防火墙配置
sudo firewall-cmd --reload

# 查看开放的端口
sudo firewall-cmd --list-ports
```

### 4.7 创建部署目录

```bash
# 创建项目部署目录
sudo mkdir -p /opt/payment-system
cd /opt/payment-system

# 解压部署包
unzip /tmp/payment-deployment.zip

# 设置目录权限
sudo chown -R $USER:$USER /opt/payment-system
```

---

## 5. 容器运行

### 5.1 导入Docker镜像

```bash
# 进入部署目录
cd /opt/payment-system/deployment-package

# 导入后端镜像
docker load -i payment-backend-1.0.0.tar

# 导入前端镜像
docker load -i payment-frontend-1.0.0.tar

# 验证镜像导入
docker images | grep payment
```

### 5.2 配置环境变量

创建环境变量文件：

```bash
# 创建.env文件
cat > .env << 'EOF'
# MySQL配置
MYSQL_ROOT_PASSWORD=root123456
MYSQL_DATABASE=payment_system
MYSQL_USER=payment
MYSQL_PASSWORD=payment123456

# Redis配置
REDIS_PASSWORD=redis123456

# 后端配置
SPRING_PROFILES_ACTIVE=prod
JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC

# 时区配置
TZ=Asia/Shanghai
EOF

# 保护敏感信息
chmod 600 .env
```

### 5.3 修改docker-compose.yml（如需要）

```bash
# 编辑docker-compose.yml
vi docker-compose.yml
```

主要修改项：
- 端口映射：根据服务器实际情况调整
- 卷挂载路径：确保路径存在且有权限
- 环境变量：根据实际需求调整

### 5.4 启动容器

```bash
# 启动所有服务
docker-compose up -d

# 查看容器状态
docker-compose ps

# 查看服务日志
docker-compose logs -f
```

**启动参数说明：**
- `-d`：后台运行
- `-f`：跟踪日志输出

### 5.5 查看容器运行状态

```bash
# 查看所有容器
docker ps -a

# 查看特定容器状态
docker ps | grep payment

# 查看容器详细信息
docker inspect payment-backend
docker inspect payment-frontend
docker inspect payment-mysql
docker inspect payment-redis
```

### 5.6 停止和重启容器

```bash
# 停止所有服务
docker-compose stop

# 重启所有服务
docker-compose restart

# 重启特定服务
docker-compose restart payment-backend

# 停止并删除容器
docker-compose down

# 停止并删除容器及数据卷（谨慎使用）
docker-compose down -v
```

### 5.7 更新容器

```bash
# 停止容器
docker-compose down

# 删除旧镜像
docker rmi payment-backend:1.0.0
docker rmi payment-frontend:1.0.0

# 导入新镜像
docker load -i payment-backend-new-1.0.0.tar
docker load -i payment-frontend-new-1.0.0.tar

# 更新docker-compose.yml中的镜像版本
# 然后启动新容器
docker-compose up -d
```

---

## 6. 后端日志管理

### 6.1 配置日志持久化

Docker Compose已配置日志卷挂载：

```yaml
volumes:
  - backend-logs:/app/logs
```

### 6.2 查看容器日志

```bash
# 实时查看后端日志
docker logs -f payment-backend

# 查看最近100行日志
docker logs --tail 100 payment-backend

# 查看最近1小时的日志
docker logs --since 1h payment-backend

# 查看特定时间段的日志
docker logs --since "2024-01-01T00:00:00" --until "2024-01-01T23:59:59" payment-backend

# 导出日志到文件
docker logs payment-backend > backend-logs.txt
```

### 6.3 查看应用内部日志

```bash
# 进入后端容器
docker exec -it payment-backend sh

# 查看应用日志文件
cat /app/logs/payment-system.log

# 查看日志文件大小
ls -lh /app/logs/

# 实时监控日志文件
tail -f /app/logs/payment-system.log

# 搜索特定关键词
grep "ERROR" /app/logs/payment-system.log
grep "WARN" /app/logs/payment-system.log

# 退出容器
exit
```

### 6.4 配置日志轮转

Docker已配置日志轮转：

```json
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "100m",
    "max-file": "3"
  }
}
```

这意味着：
- 每个日志文件最大100MB
- 最多保留3个日志文件
- 超过限制会自动删除旧日志

### 6.5 日志备份策略

创建日志备份脚本：

```bash
# 创建日志备份脚本
cat > /opt/payment-system/backup-logs.sh << 'EOF'
#!/bin/bash

# 配置
BACKUP_DIR="/opt/payment-system/backup/logs"
LOG_DIR="/var/lib/docker/volumes/payment-backend-logs/_data"
DATE=$(date +%Y%m%d_%H%M%S)

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份日志
tar -czf $BACKUP_DIR/backend-logs-$DATE.tar.gz -C $LOG_DIR .

# 删除30天前的备份
find $BACKUP_DIR -name "*.tar.gz" -mtime +30 -delete

echo "日志备份完成: $BACKUP_DIR/backend-logs-$DATE.tar.gz"
EOF

# 添加执行权限
chmod +x /opt/payment-system/backup-logs.sh

# 添加到crontab（每天凌晨2点备份）
crontab -e
# 添加以下行
0 2 * * * /opt/payment-system/backup-logs.sh >> /opt/payment-system/backup-logs.log 2>&1
```

### 6.6 日志分析

```bash
# 统计错误数量
docker logs payment-backend 2>&1 | grep -c "ERROR"

# 查看最近的错误
docker logs payment-backend 2>&1 | grep "ERROR" | tail -20

# 查看API请求统计
docker logs payment-backend 2>&1 | grep "GET\|POST\|PUT\|DELETE" | wc -l

# 查看慢查询
docker logs payment-backend 2>&1 | grep -i "slow"
```

---

## 7. MySQL数据持久化

### 7.1 数据卷配置

Docker Compose已配置MySQL数据持久化：

```yaml
volumes:
  - mysql-data:/var/lib/mysql
```

### 7.2 查看数据卷

```bash
# 列出所有数据卷
docker volume ls

# 查看MySQL数据卷详细信息
docker volume inspect payment_mysql-data

# 查看数据卷占用空间
docker system df -v | grep mysql
```

### 7.3 数据备份

#### 方式1：使用mysqldump备份

```bash
# 创建备份目录
mkdir -p /opt/payment-system/backup/mysql

# 备份整个数据库
docker exec payment-mysql mysqldump -uroot -proot123456 \
  --single-transaction --routines --triggers \
  payment_system > /opt/payment-system/backup/mysql/payment_system_$(date +%Y%m%d_%H%M%S).sql

# 备份所有数据库
docker exec payment-mysql mysqldump -uroot -proot123456 \
  --all-databases --single-transaction --routines --triggers \
  > /opt/payment-system/backup/mysql/all_databases_$(date +%Y%m%d_%H%M%S).sql

# 压缩备份
gzip /opt/payment-system/backup/mysql/payment_system_*.sql
```

#### 方式2：使用数据卷备份

```bash
# 停止MySQL容器
docker-compose stop payment-mysql

# 备份数据卷
docker run --rm -v payment_mysql-data:/data -v /opt/payment-system/backup:/backup \
  alpine tar czf /backup/mysql-data-$(date +%Y%m%d_%H%M%S).tar.gz -C /data .

# 启动MySQL容器
docker-compose start payment-mysql
```

### 7.4 数据恢复

```bash
# 从SQL文件恢复
docker exec -i payment-mysql mysql -uroot -proot123456 payment_system < /opt/payment-system/backup/mysql/payment_system_20240101_120000.sql

# 从压缩文件恢复
gunzip < /opt/payment-system/backup/mysql/payment_system_20240101_120000.sql.gz | \
  docker exec -i payment-mysql mysql -uroot -proot123456 payment_system

# 从数据卷备份恢复
docker run --rm -v payment_mysql-data:/data -v /opt/payment-system/backup:/backup \
  alpine sh -c "rm -rf /data/* && tar xzf /backup/mysql-data-20240101_120000.tar.gz -C /data"
```

### 7.5 自动备份脚本

```bash
# 创建自动备份脚本
cat > /opt/payment-system/backup-mysql.sh << 'EOF'
#!/bin/bash

# 配置
BACKUP_DIR="/opt/payment-system/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
RETENTION_DAYS=30

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
docker exec payment-mysql mysqldump -uroot -proot123456 \
  --single-transaction --routines --triggers \
  payment_system | gzip > $BACKUP_DIR/payment_system_$DATE.sql.gz

# 删除旧备份
find $BACKUP_DIR -name "*.sql.gz" -mtime +$RETENTION_DAYS -delete

# 记录日志
echo "[$(date '+%Y-%m-%d %H:%M:%S')] MySQL备份完成: payment_system_$DATE.sql.gz" >> /opt/payment-system/backup-mysql.log

# 检查备份文件大小
BACKUP_SIZE=$(du -h $BACKUP_DIR/payment_system_$DATE.sql.gz | cut -f1)
echo "备份文件大小: $BACKUP_SIZE"
EOF

# 添加执行权限
chmod +x /opt/payment-system/backup-mysql.sh

# 添加到crontab（每天凌晨3点备份）
crontab -e
# 添加以下行
0 3 * * * /opt/payment-system/backup-mysql.sh >> /opt/payment-system/backup-mysql.log 2>&1
```

### 7.6 数据迁移

```bash
# 导出数据
docker exec payment-mysql mysqldump -uroot -proot123456 \
  --single-transaction --routines --triggers \
  payment_system > payment_system_export.sql

# 导入到新数据库
docker exec -i new-payment-mysql mysql -uroot -proot123456 payment_system < payment_system_export.sql
```

### 7.7 数据卷扩容

```bash
# 查看数据卷大小
docker system df -v

# 如果需要扩容，可以创建新的数据卷并迁移数据
docker volume create mysql-data-new

# 停止容器
docker-compose stop payment-mysql

# 迁移数据
docker run --rm -v payment_mysql-data:/from -v mysql-data-new:/to \
  alpine sh -c "cp -a /from/. /to/"

# 修改docker-compose.yml使用新数据卷
# 然后启动容器
docker-compose start payment-mysql
```

---

## 8. 验证步骤

### 8.1 验证容器运行状态

```bash
# 查看所有容器状态
docker-compose ps

# 检查容器健康状态
docker inspect payment-backend | grep -A 10 Health
docker inspect payment-frontend | grep -A 10 Health
docker inspect payment-mysql | grep -A 10 Health
docker inspect payment-redis | grep -A 10 Health

# 查看容器资源使用情况
docker stats
```

### 8.2 验证后端服务

```bash
# 检查后端端口是否监听
netstat -tuln | grep 8080

# 测试API端点
curl http://localhost:8080/api/auth/login -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 查看后端日志
docker logs payment-backend | tail -50
```

### 8.3 验证前端服务

```bash
# 检查前端端口是否监听
netstat -tuln | grep 80

# 测试前端页面
curl -I http://localhost/

# 在浏览器中访问
# http://your-server-ip/
```

### 8.4 验证数据库连接

```bash
# 进入MySQL容器
docker exec -it payment-mysql mysql -uroot -proot123456

# 查看数据库
SHOW DATABASES;

# 使用payment_system数据库
USE payment_system;

# 查看表
SHOW TABLES;

# 查看数据
SELECT * FROM sys_admin;
SELECT * FROM window;
SELECT * FROM payment_refund LIMIT 10;

# 退出MySQL
EXIT;
```

### 8.5 验证Redis连接

```bash
# 进入Redis容器
docker exec -it payment-redis redis-cli -a redis123456

# 测试连接
PING

# 查看所有键
KEYS *

# 退出Redis
EXIT
```

### 8.6 验证日志输出

```bash
# 查看后端日志
docker logs payment-backend | tail -100

# 查看前端日志
docker logs payment-frontend | tail -100

# 查看MySQL日志
docker logs payment-mysql | tail -100

# 查看Redis日志
docker logs payment-redis | tail -100
```

### 8.7 验证数据持久化

```bash
# 停止容器
docker-compose stop

# 删除容器（不删除数据卷）
docker-compose rm -f

# 重新启动容器
docker-compose up -d

# 验证数据是否保留
docker exec -it payment-mysql mysql -uroot -proot123456 -e "USE payment_system; SELECT COUNT(*) FROM sys_admin;"

# 查看数据卷
docker volume ls
docker volume inspect payment_mysql-data
```

### 8.8 验证网络连接

```bash
# 查看Docker网络
docker network ls
docker network inspect payment_payment-network

# 测试容器间网络连接
docker exec payment-backend ping payment-mysql
docker exec payment-backend ping payment-redis
docker exec payment-frontend ping payment-backend

# 查看容器IP地址
docker inspect payment-backend | grep IPAddress
docker inspect payment-mysql | grep IPAddress
```

### 8.9 性能验证

```bash
# 查看容器资源使用
docker stats --no-stream

# 查看系统资源
top
free -h
df -h

# 压力测试（可选）
# 安装ab工具
yum install -y httpd-tools

# 进行简单的压力测试
ab -n 1000 -c 10 http://localhost:8080/api/auth/login
```

### 8.10 功能验证清单

- [ ] 前端页面可以正常访问
- [ ] 用户登录功能正常
- [ ] 窗口管理功能正常
- [ ] 缴费退费管理功能正常
- [ ] 预约管理功能正常
- [ ] 数据看板显示正常
- [ ] 数据可以正常保存
- [ ] 日志正常输出
- [ ] 容器健康检查通过
- [ ] 数据持久化正常

---

## 9. 常见问题排查

### 9.1 容器无法启动

```bash
# 查看容器日志
docker logs payment-backend

# 检查容器状态
docker ps -a

# 查看容器详细信息
docker inspect payment-backend

# 常见原因：
# 1. 端口被占用
netstat -tuln | grep 8080

# 2. 内存不足
free -h

# 3. 磁盘空间不足
df -h

# 4. 配置错误
docker-compose config
```

### 9.2 数据库连接失败

```bash
# 检查MySQL容器状态
docker ps | grep mysql

# 测试MySQL连接
docker exec -it payment-mysql mysql -uroot -proot123456

# 检查网络连接
docker exec payment-backend ping payment-mysql

# 检查环境变量
docker exec payment-backend env | grep MYSQL

# 查看后端日志
docker logs payment-backend | grep -i mysql
```

### 9.3 前端无法访问后端API

```bash
# 检查nginx配置
docker exec payment-frontend cat /etc/nginx/conf.d/default.conf

# 测试后端API
curl http://localhost:8080/api/auth/login -X POST \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 检查网络连接
docker exec payment-frontend ping payment-backend

# 查看nginx日志
docker logs payment-frontend
```

### 9.4 日志文件过大

```bash
# 查看日志文件大小
docker exec payment-backend ls -lh /app/logs/

# 清理旧日志
docker exec payment-backend sh -c "find /app/logs -name '*.log' -mtime +7 -delete"

# 配置日志轮转
# 已在daemon.json中配置
```

### 9.5 数据卷空间不足

```bash
# 查看数据卷大小
docker system df -v

# 清理未使用的资源
docker system prune -a

# 清理未使用的数据卷
docker volume prune

# 扩容数据卷
# 参考前面的数据卷扩容步骤
```

### 9.6 容器重启频繁

```bash
# 查看容器重启次数
docker ps -a

# 查看容器日志
docker logs payment-backend --tail 100

# 检查健康检查状态
docker inspect payment-backend | grep -A 10 Health

# 检查资源限制
docker inspect payment-backend | grep -A 5 Memory
docker inspect payment-backend | grep -A 5 Cpu
```

### 9.7 权限问题

```bash
# 检查文件权限
ls -la /opt/payment-system/

# 修复权限
sudo chown -R $USER:$USER /opt/payment-system/

# 检查容器内文件权限
docker exec payment-backend ls -la /app/logs/
```

### 9.8 时间同步问题

```bash
# 检查容器时区
docker exec payment-backend date
docker exec payment-mysql date

# 检查主机时区
timedatectl

# 同步时间
sudo ntpdate time.nist.gov
```

---

## 附录

### A. 快速命令参考

```bash
# 启动所有服务
docker-compose up -d

# 停止所有服务
docker-compose stop

# 重启所有服务
docker-compose restart

# 查看服务状态
docker-compose ps

# 查看服务日志
docker-compose logs -f

# 重新构建并启动
docker-compose up -d --build

# 停止并删除容器
docker-compose down

# 停止并删除容器及数据卷
docker-compose down -v
```

### B. 端口映射参考

| 服务 | 容器端口 | 主机端口 | 说明 |
|------|---------|---------|------|
| payment-frontend | 80 | 80 | 前端访问端口 |
| payment-backend | 8080 | 8080 | 后端API端口 |
| payment-mysql | 3306 | 3306 | MySQL数据库端口 |
| payment-redis | 6379 | 6379 | Redis缓存端口 |

### C. 默认账号密码

| 服务 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| MySQL | root | root123456 | 数据库管理员 |
| MySQL | payment | payment123456 | 应用数据库用户 |
| Redis | - | redis123456 | Redis密码 |
| 应用 | admin | admin123 | 默认管理员账号 |

### D. 目录结构参考

```
/opt/payment-system/
├── deployment-package/
│   ├── payment-backend-1.0.0.tar
│   ├── payment-frontend-1.0.0.tar
│   ├── docker-compose.yml
│   └── init-mysql.sql
├── backup/
│   ├── logs/
│   └── mysql/
├── backup-logs.sh
└── backup-mysql.sh
```

### E. 联系与支持

如有问题，请查看：
- 项目文档：`docs/`目录
- 日志文件：`/app/logs/`目录
- Docker日志：`docker logs <container_name>`

---

**文档版本：** 1.0.0  
**最后更新：** 2024年  
**适用环境：** CentOS 7 + Docker + Docker Compose
