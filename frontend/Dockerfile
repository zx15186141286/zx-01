# =====================================================
# 前端服务Dockerfile - 基于Nginx Alpine
# 优化镜像大小，配置健康检查
# =====================================================

# 使用Nginx Alpine版本作为基础镜像（体积更小）
FROM nginx:1.25-alpine

# 设置镜像元数据
LABEL maintainer="ecommerce-team@example.com"
LABEL version="1.0"
LABEL description="E-commerce Frontend Service - Nginx Static Server"

# 安装curl用于健康检查
RUN apk add --no-cache curl

# 删除默认配置和页面
RUN rm -rf /etc/nginx/conf.d/default.conf /usr/share/nginx/html/*

# 复制自定义Nginx配置
COPY nginx/nginx.conf /etc/nginx/nginx.conf

# 复制静态文件
COPY static/ /usr/share/nginx/html/

# 设置文件权限
RUN chown -R nginx:nginx /usr/share/nginx/html && \
    chmod -R 755 /usr/share/nginx/html

# 创建日志目录
RUN mkdir -p /var/log/nginx && \
    chown -R nginx:nginx /var/log/nginx

# 暴露端口
EXPOSE 80

# 健康检查配置
# 每30秒检查一次，超时5秒，启动等待10秒，连续3次失败则认为不健康
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD curl -f http://localhost/health || exit 1

# 使用Nginx的默认入口点
CMD ["nginx", "-g", "daemon off;"]
