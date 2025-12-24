#!/bin/bash
# =====================================================
# 金丝雀发布脚本
# 用法: ./canary-deploy.sh [start|promote|rollback]
# =====================================================

set -e

NAMESPACE="ecommerce"
STABLE_DEPLOYMENT="ecommerce-backend-stable"
CANARY_DEPLOYMENT="ecommerce-backend-canary"
NEW_IMAGE="${2:-ecommerce-backend:latest}"

show_usage() {
    echo "用法: $0 [start|promote|rollback] [image]"
    echo ""
    echo "命令:"
    echo "  start    - 启动金丝雀发布，部署新版本"
    echo "  promote  - 提升金丝雀版本为稳定版本"
    echo "  rollback - 回滚金丝雀发布"
    echo ""
    echo "示例:"
    echo "  $0 start ecommerce-backend:v1.1.0"
    echo "  $0 promote"
    echo "  $0 rollback"
}

start_canary() {
    echo "========================================"
    echo "启动金丝雀发布"
    echo "========================================"
    echo "新镜像: $NEW_IMAGE"
    echo ""
    
    # 更新金丝雀Deployment镜像
    echo "1. 更新金丝雀版本镜像..."
    kubectl set image deployment/${CANARY_DEPLOYMENT} \
        backend=${NEW_IMAGE} -n ${NAMESPACE}
    
    # 扩展金丝雀副本
    echo "2. 扩展金丝雀副本到1..."
    kubectl scale deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --replicas=1
    
    # 等待就绪
    echo "3. 等待金丝雀版本就绪..."
    kubectl rollout status deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --timeout=300s
    
    echo ""
    echo "========================================"
    echo "金丝雀发布已启动"
    echo "约20%流量将路由到新版本"
    echo "请监控指标确认新版本稳定后执行promote"
    echo "========================================"
}

promote_canary() {
    echo "========================================"
    echo "提升金丝雀版本为稳定版本"
    echo "========================================"
    
    # 获取金丝雀镜像
    CANARY_IMAGE=$(kubectl get deployment ${CANARY_DEPLOYMENT} -n ${NAMESPACE} \
        -o jsonpath='{.spec.template.spec.containers[0].image}')
    echo "金丝雀镜像: $CANARY_IMAGE"
    
    # 更新稳定版本
    echo "1. 更新稳定版本镜像..."
    kubectl set image deployment/${STABLE_DEPLOYMENT} \
        backend=${CANARY_IMAGE} -n ${NAMESPACE}
    
    # 等待稳定版本更新完成
    echo "2. 等待稳定版本更新..."
    kubectl rollout status deployment/${STABLE_DEPLOYMENT} -n ${NAMESPACE} --timeout=300s
    
    # 缩减金丝雀副本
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
    
    # 直接缩减金丝雀副本
    echo "缩减金丝雀副本到0..."
    kubectl scale deployment/${CANARY_DEPLOYMENT} -n ${NAMESPACE} --replicas=0
    
    echo ""
    echo "========================================"
    echo "金丝雀发布已回滚"
    echo "所有流量已恢复到稳定版本"
    echo "========================================"
}

# 主逻辑
case "$1" in
    start)
        start_canary
        ;;
    promote)
        promote_canary
        ;;
    rollback)
        rollback_canary
        ;;
    *)
        show_usage
        exit 1
        ;;
esac
