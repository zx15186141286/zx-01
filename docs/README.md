# 电商数据管理系统 - 技术文档

## 项目概述

本项目是一个基于Docker容器化技术的电商数据管理系统，包含前端服务、后端API服务和数据库服务，实现了完整的CI/CD流水线。

### 技术栈

| 组件 | 技术 | 版本 |
|------|------|------|
| 前端 | Nginx + HTML/CSS/JS | 1.25 |
| 后端 | Spring Boot | 3.2.0 |
| 数据库 | MySQL | 8.0 |
| 容器化 | Docker + Docker Compose | 24.x |
| 容器编排 | Kubernetes | 1.28+ |
| CI/CD | Jenkins / GitLab CI | - |
| 监控 | Prometheus + Grafana | - |

## 项目结构

```
ecommerce-docker-system/
├── frontend/                  # 前端服务
│   ├── Dockerfile            # 前端镜像构建文件
│   ├── nginx/                # Nginx配置
│   └── static/               # 静态资源
├── backend/                   # 后端API服务
│   ├── Dockerfile            # 后端镜像构建文件（多阶段构建）
│   ├── pom.xml               # Maven配置
│   └── src/                  # Java源码
├── database/                  # 数据库服务
│   ├── Dockerfile            # 数据库镜像构建文件
│   ├── config/               # MySQL配置
│   └── init/                 # 初始化脚本
├── k8s/                       # Kubernetes配置
│   ├── base/                 # 基础配置
│   └── overlays/             # 环境覆盖配置
├── monitoring/                # 监控配置
│   ├── prometheus/           # Prometheus配置
│   ├── grafana/              # Grafana配置
│   └── alertmanager/         # 告警配置
├── scripts/                   # 部署脚本
├── docker-compose.yml         # Docker Compose编排文件
├── docker-compose.monitoring.yml # 监控组件编排
├── Jenkinsfile               # Jenkins流水线
├── .gitlab-ci.yml            # GitLab CI配置
└── docs/                      # 文档目录
```

## 快速开始

### 环境要求

- Docker 20.10+
- Docker Compose 2.0+
- 至少4GB可用内存
- 至少10GB磁盘空间

### 启动服务

```bash
# 1. 克隆项目
git clone <repository-url>
cd ecommerce-docker-system

# 2. 复制环境变量配置
cp .env.example .env

# 3. 构建并启动所有服务
docker-compose up -d --build

# 4. 查看服务状态
docker-compose ps

# 5. 查看日志
docker-compose logs -f
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端页面 | http://localhost | 电商首页 |
| API接口 | http://localhost:8080/api | 后端API |
| Swagger文档 | http://localhost:8080/api/swagger-ui.html | API文档 |
| Prometheus | http://localhost:9090 | 监控数据 |
| Grafana | http://localhost:3000 | 监控面板 |

## API接口文档

### 商品接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/products | 分页查询商品列表 |
| GET | /api/products/{id} | 查询商品详情 |
| POST | /api/products | 创建商品 |
| PUT | /api/products/{id} | 更新商品 |
| DELETE | /api/products/{id} | 删除商品 |
| GET | /api/products/hot | 获取热门商品 |
| GET | /api/products/new | 获取新品 |
| GET | /api/products/search | 搜索商品 |

### 分类接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/categories | 查询所有分类 |
| GET | /api/categories/{id} | 查询分类详情 |
| POST | /api/categories | 创建分类 |
| PUT | /api/categories/{id} | 更新分类 |
| DELETE | /api/categories/{id} | 删除分类 |

## Dockerfile说明

### 后端Dockerfile（多阶段构建）

```dockerfile
# 第一阶段：构建
FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# 第二阶段：运行
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

**优化点：**
1. 使用Alpine基础镜像减小体积
2. 分离依赖下载和代码编译，利用Docker缓存
3. 使用分层JAR提高构建效率
4. 运行阶段只包含JRE，不含JDK

### 前端Dockerfile

```dockerfile
FROM nginx:1.25-alpine
COPY nginx/nginx.conf /etc/nginx/nginx.conf
COPY static/ /usr/share/nginx/html/
EXPOSE 80
HEALTHCHECK --interval=30s --timeout=5s \
    CMD curl -f http://localhost/health || exit 1
CMD ["nginx", "-g", "daemon off;"]
```

## 部署指南

### Docker Compose部署

```bash
# 启动所有服务
docker-compose up -d

# 启动带监控的完整服务
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d

# 停止服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v
```

### Kubernetes部署

```bash
# 部署到开发环境
kubectl apply -k k8s/overlays/development

# 部署到生产环境
kubectl apply -k k8s/overlays/production

# 查看部署状态
kubectl get pods -n ecommerce

# 查看服务
kubectl get svc -n ecommerce
```

### 蓝绿部署

```bash
# 切换到绿色版本
./scripts/blue-green-switch.sh green

# 切换到蓝色版本
./scripts/blue-green-switch.sh blue
```

### 金丝雀发布

```bash
# 启动金丝雀发布
./scripts/canary-deploy.sh start ecommerce-backend:v1.1.0

# 提升金丝雀版本
./scripts/canary-deploy.sh promote

# 回滚金丝雀发布
./scripts/canary-deploy.sh rollback
```

## 故障排查

### 常见问题

**1. 数据库连接失败**
```bash
# 检查数据库容器状态
docker-compose ps database

# 查看数据库日志
docker-compose logs database

# 进入数据库容器测试连接
docker exec -it ecommerce-database mysql -u root -p
```

**2. 后端服务启动失败**
```bash
# 查看后端日志
docker-compose logs backend

# 检查健康状态
curl http://localhost:8080/api/actuator/health
```

**3. 前端无法访问后端API**
```bash
# 检查Nginx配置
docker exec ecommerce-frontend nginx -t

# 查看Nginx日志
docker-compose logs frontend
```

### 日志位置

| 服务 | 容器内路径 | 说明 |
|------|------------|------|
| 后端 | /app/logs | Spring Boot日志 |
| 前端 | /var/log/nginx | Nginx访问和错误日志 |
| 数据库 | /var/log/mysql | MySQL日志 |

## 监控告警

### Prometheus指标

- `http_server_requests_seconds` - HTTP请求耗时
- `jvm_memory_used_bytes` - JVM内存使用
- `hikaricp_connections` - 数据库连接池状态
- `process_cpu_usage` - CPU使用率

### 告警规则

- 服务不可用（>1分钟）
- API响应时间过长（P95>2s）
- 错误率过高（>5%）
- 内存使用率过高（>85%）
- 磁盘空间不足（<20%）

## 安全注意事项

1. 生产环境必须修改默认密码
2. 数据库端口不建议对外暴露
3. 使用HTTPS加密传输
4. 定期更新基础镜像
5. 使用Secret管理敏感信息
