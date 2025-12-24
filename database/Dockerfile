# MySQL数据库服务Dockerfile
# 使用MySQL 8.0官方镜像作为基础镜像
FROM mysql:8.0

# 设置镜像元数据
LABEL maintainer="ecommerce-team@example.com"
LABEL version="1.0"
LABEL description="E-commerce MySQL Database Service"

# 设置环境变量
ENV MYSQL_DATABASE=ecommerce
ENV MYSQL_USER=ecommerce_user
ENV MYSQL_PASSWORD=ecommerce_pass
ENV MYSQL_ROOT_PASSWORD=root_password

# 设置MySQL配置
ENV MYSQL_CHARACTER_SET_SERVER=utf8mb4
ENV MYSQL_COLLATION_SERVER=utf8mb4_unicode_ci

# 复制自定义MySQL配置文件
COPY config/my.cnf /etc/mysql/conf.d/custom.cnf

# 复制初始化脚本到Docker入口点目录
# MySQL会自动按字母顺序执行此目录下的.sql和.sh文件
COPY init/*.sql /docker-entrypoint-initdb.d/

# 设置初始化脚本权限
RUN chmod 644 /docker-entrypoint-initdb.d/*.sql

# 创建数据目录并设置权限
RUN mkdir -p /var/lib/mysql && \
    chown -R mysql:mysql /var/lib/mysql

# 暴露MySQL默认端口
EXPOSE 3306

# 健康检查配置
# 每30秒检查一次，超时10秒，启动等待60秒，连续3次失败则认为不健康
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD mysqladmin ping -h localhost -u root -p${MYSQL_ROOT_PASSWORD} || exit 1

# 使用默认的MySQL入口点和命令
CMD ["mysqld"]
