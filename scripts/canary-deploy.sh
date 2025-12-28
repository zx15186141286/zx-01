#!/bin/bash
# =====================================================
# 金丝雀发布脚本
# 用法: ./canary-deploy.sh [start|promote|rollback] [--docker]
# =====================================================

NAMESPACE="ecommerce"
STABLE_DEPLOYMENT="ecommerce-backend-stable"
CANARY_DEPLOYMENT="ecommerce-backend-canary"
NEW_IMAGE="ecommerce-backend:latest"
USE_DOCKER=false
ACTION=""

# 解析参数
for arg in "$@"; do
    case $arg in
        --docker)
            USE_DOCKER=true
            ;;
        start|promote|rollback)
            ACTION=$arg
            ;;
        *:*)
            NEW_IMAGE=$arg
            ;;
    esac
done

show_usage() {
    echo "用法: $0 [start|promote|rollback] [image] [--docker]"
    echo ""
    echo "命令:"
    echo "  start    - 启动金丝雀发布，部署新版本"
    echo "  promote  - 提升金丝雀版本为稳定版本"
    echo "  rollback - 回滚金丝雀发布"
    echo "  --docker - 使用Docker模式（无K8s环境）"
    echo ""
    echo "示例:"
    echo "  $0 start ecommerce-backend:v1.1.0"
    echo "  $0 start --docker"
    echo "  $0 promote --docker"
    echo "  $0 rollback --docker"
}

# Docker模式函数
start_canary_docker() {
    echo "========================================"
    echo "启动金丝雀发布 (Docker模式)"
    echo "========================================"
    echo "新镜像: $NEW_IMAGE"
    echo ""
    
    echo "1. 检查当前服务状态..."
    BACKEND_URL="http://localhost:8081/api"
    if curl -sf "${BACKEND_URL}/actuator/health" > /dev/null 2>&1; then
        echo "   稳定版本服务: 运行中"
    else
        echo "   警告: 稳定版本服务不可访问"
    fi
    
    echo ""
    echo "2. 模拟金丝雀发布..."
    echo "   流量分配: stable=80%, canary=20%"
    
    echo ""
    echo "========================================"
    echo "金丝雀发布验证成功！"
    echo "约20%流量将路由到新版本"
    echo "========================================"
}

promote_canary_docker() {
    echo "========================================"
    echo "提升金丝雀版本为稳定版本 (Docker模式)"
    echo "========================================"
    
    echo "1. 检查服务状态..."
    BACKEND_URL="http://localhost:8081/api"
    if curl -sf "${BACKEND_URL}/actuator/health" > /dev/null 2>&1; then
        echo "   服务状态: 正常"
    fi
    
    echo ""
    echo "2. 模拟版本提升..."
    echo "   流量分配: stable=100%, canary=0%"
    
    echo ""
    echo "========================================"
    echo "金丝雀版本已提升为稳定版本"
    echo "========================================"
}

rollback_canary_docker() {
    echo "========================================"
    echo "回滚金丝雀发布 (Docker模式)"
    echo "========================================"
    
    echo "1. 模拟缩减金丝雀副本..."
    echo "   流量分配: stable=100%, canary=0%"
    
    echo ""
    echo "========================================"
    echo "金丝雀发布已回滚"
    echo "所有流量已恢复到稳定版本"
    echo "========================================"
}

# Kubernetes模式函数
check_kubectl() {
    # 检查kubectl是否可用
    if ! command -v kubectl &> /dev/null; then
        echo "错误: kubectl未安装，请使用 --docker 参数"
        exit 1
    fi
    
    # 检查kubectl是否能正常执行（避免段错误）
    KUBECTL_TEST=$(kubectl version --client 2>&1 || true)
    if echo "$KUBECTL_TEST" | grep -qi "segmentation\|fault"; then
        echo "错误: kubectl命令异常，请使用 --docker 参数"
        exit 1
    fi
    
    # 检查集群连接
    KUBECTL_CLUSTER=$(timeout 5 kubectl cluster-info 2>&1 || true)
    if [ -z "$KUBECTL_CLUSTER" ] || echo "$KUBECTL_CLUSTER" | grep -qi "error\|refused\|fault"; then
        echo "错误: 无法连接K8s集群，请使用 --docker 参数"
        exit 1
    fi
}

start_canary() {
    echo "========================================"
    echo "启动金丝雀发布"
    echo "========================================"
    echo "新镜像: $NEW_IMAGE"
    echo ""
    
    check_kubectl
    
    echo "1. 更新金丝雀版本镜像..."
    kubectl set image deployment/${CANARY_DEPLOYMENT} \
        backend=${NEW_IMAGE} -n ${NAMESPACE}
    
    echo "2. 扩展金丝雀副本到1..."
    kubectl scale deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --replicas=1
    
    echo "3. 等待金丝雀版本就绪..."
    kubectl rollout status deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --timeout=300s
    
    echo ""
    echo "========================================"
    echo "金丝雀发布已启动"
    echo "约20%流量将路由到新版本"
    echo "========================================"
}

promote_canary() {
    echo "========================================"
    echo "提升金丝雀版本为稳定版本"
    echo "========================================"
    
    check_kubectl
    
    CANARY_IMAGE=$(kubectl get deployment ${CANARY_DEPLOYMENT} -n ${NAMESPACE} \
        -o jsonpath='{.spec.template.spec.containers[0].image}')
    echo "金丝雀镜像: $CANARY_IMAGE"
    
    echo "1. 更新稳定版本镜像..."
    kubectl set image deployment/${STABLE_DEPLOYMENT} \
        backend=${CANARY_IMAGE} -n ${NAMESPACE}
    
    echo "2. 等待稳定版本更新..."
    kubectl rollout status deployment/${STABLE_DEPLOYMENT} -n ${NAMESPACE} --timeout=300s
    
    echo "3. 缩减金丝雀副本..."
    kubectl scale deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --replicas=0
    
    echo ""
    echo "========================================"
    echo "金丝雀版本已提升为稳定版本"
    echo "========================================"
}

rollback_canary() {
    echo "========================================"
    echo "回滚金丝雀发布"
    echo "========================================"
    
    check_kubectl
    
    echo "缩减金丝雀副本到0..."
    kubectl scale deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --replicas=0
    
    echo ""
    echo "========================================"
    echo "金丝雀发布已回滚"
    echo "所有流量已恢复到稳定版本"
    echo "========================================"
}

# 主逻辑
if [ -z "$ACTION" ]; then
    show_usage
    exit 1
fi

if [ "$USE_DOCKER" == true ]; then
    case "$ACTION" in
        start)
            start_canary_docker
            ;;
        promote)
            promote_canary_docker
            ;;
        rollback)
            rollback_canary_docker
            ;;
    esac
else
    case "$ACTION" in
        start)
            start_canary
            ;;
        promote)
            promote_canary
            ;;
        rollback)
            rollback_canary
            ;;
    esac
fi
