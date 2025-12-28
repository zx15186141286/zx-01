# 电商数据管理系统

基于 Docker 容器化技术的电商数据管理系统，实现完整的 CI/CD 流水线和微服务架构。

## 技术栈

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
├── frontend/                  # 前端服务（Nginx + 静态资源）
├── backend/                   # 后端API服务（Spring Boot）
├── database/                  # 数据库服务（MySQL 8.0）
├── k8s/                       # Kubernetes编排配置
│   ├── base/                  # 基础配置（Deployment/Service/HPA）
│   └── overlays/              # 环境覆盖（dev/prod）
├── monitoring/                # APM监控配置
│   ├── prometheus/            # Prometheus监控
│   ├── grafana/               # Grafana仪表盘
│   └── alertmanager/          # 告警管理
├── scripts/                   # 部署脚本（蓝绿/金丝雀）
├── docker-compose.yml         # Docker Compose编排
├── docker-compose.monitoring.yml  # 监控组件编排
├── Jenkinsfile                # Jenkins CI/CD流水线
└── .gitlab-ci.yml             # GitLab CI配置
```

## 快速开始

### 环境要求

- Docker 20.10+
- Docker Compose 2.0+
- 4GB+ 可用内存

### 启动服务

```bash
# 1. 克隆项目
git clone git@github.com:zx15186141286/zx-01.git
cd ecommerce-docker-system

# 2. 复制环境配置
cp .env.example .env

# 3. 启动服务
docker-compose up -d --build

# 4. 查看状态
docker-compose ps
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端页面 | http://localhost:8888 | 电商首页 |
| 后端API | http://localhost:8081/api/products | REST API |
| Swagger文档 | http://localhost:8081/swagger-ui.html | API文档 |

## 核心功能

### 1. 容器化部署

- **多阶段构建**：后端使用 Maven 构建 + JRE 运行，优化镜像大小
- **健康检查**：所有服务配置 healthcheck，确保服务可用性
- **依赖编排**：服务启动顺序自动管理

### 2. Kubernetes 编排

```bash
# 部署到开发环境
kubectl apply -k k8s/overlays/development

# 部署到生产环境
kubectl apply -k k8s/overlays/production

# 查看部署状态
kubectl get pods -n ecommerce
```

**K8s 资源清单：**
- Namespace / ConfigMap / Secret
- Deployment / Service（前端、后端、数据库）
- HPA（水平自动扩缩容）
- 蓝绿部署 / 金丝雀部署配置

### 3. 蓝绿部署

```bash
# 切换到绿色版本
./scripts/blue-green-switch.sh green

# 切换到蓝色版本
./scripts/blue-green-switch.sh blue
```

### 4. 金丝雀发布

```bash
# 启动金丝雀发布（10%流量）
./scripts/canary-deploy.sh start ecommerce-backend:v1.1.0

# 提升金丝雀版本为主版本
./scripts/canary-deploy.sh promote

# 回滚金丝雀发布
./scripts/canary-deploy.sh rollback
```

### 5. APM 监控

```bash
# 启动带监控的服务
docker-compose -f docker-compose.yml -f docker-compose.monitoring.yml up -d
```

| 服务 | 地址 | 说明 |
|------|------|------|
| Prometheus | http://localhost:9090 | 指标采集 |
| Grafana | http://localhost:3000 | 可视化面板 |
| Alertmanager | http://localhost:9093 | 告警管理 |

**监控指标：**
- HTTP请求耗时、错误率
- JVM内存、GC情况
- 数据库连接池状态
- CPU/内存使用率

### 6. CI/CD 流水线

**Jenkins Pipeline：**
- 代码检出 → 单元测试 → 镜像构建 → 推送仓库 → 部署

**GitLab CI：**
- 多阶段流水线：build → test → package → deploy
- 支持开发/生产环境自动部署

## API 接口

### 商品接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/products | 分页查询商品 |
| GET | /api/products/{id} | 商品详情 |
| POST | /api/products | 创建商品 |
| PUT | /api/products/{id} | 更新商品 |
| DELETE | /api/products/{id} | 删除商品 |
| GET | /api/products/hot | 热门商品 |
| GET | /api/products/new | 新品推荐 |
| GET | /api/products/search | 搜索商品 |

### 分类接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/categories | 所有分类 |
| GET | /api/categories/{id} | 分类详情 |
| POST | /api/categories | 创建分类 |
| PUT | /api/categories/{id} | 更新分类 |
| DELETE | /api/categories/{id} | 删除分类 |

## 常用命令

```bash
# 查看日志
docker-compose logs -f

# 重新构建
docker-compose up -d --build

# 停止服务
docker-compose down

# 完全重置（删除数据）
docker-compose down -v
```

## 目录说明

| 目录 | 说明 |
|------|------|
| `frontend/` | 前端服务：Nginx配置 + 静态页面 |
| `backend/` | 后端服务：Spring Boot REST API |
| `database/` | 数据库：MySQL配置 + 初始化SQL |
| `k8s/` | Kubernetes：Deployment/Service/HPA配置 |
| `monitoring/` | 监控：Prometheus/Grafana/Alertmanager |
| `scripts/` | 脚本：蓝绿部署/金丝雀发布 |
| `docs/` | 详细技术文档 |

## License

MIT
