#!/bin/bash
# =====================================================
# 蓝绿部署切换脚本
# 用法: ./blue-green-switch.sh [blue|green]
# =====================================================

set -e

NAMESPACE="ecommerce"
SERVICE_NAME="ecommerce-backend"

# 检查参数
if [ "$1" != "blue" ] && [ "$1" != "green" ]; then
    echo "用法: $0 [blue|green]"
    echo "  blue  - 切换流量到蓝色版本"
    echo "  green - 切换流量到绿色版本"
    exit 1
fi

TARGET_VERSION=$1
OTHER_VERSION=$([ "$TARGET_VERSION" == "blue" ] && echo "green" || echo "blue")

echo "========================================"
echo "蓝绿部署切换"
echo "========================================"
echo "目标版本: $TARGET_VERSION"
echo "当前时间: $(date)"
echo ""

# 检查目标Deployment是否就绪
echo "1. 检查目标Deployment状态..."
READY_REPLICAS=$(kubectl get deployment ${SERVICE_NAME}-${TARGET_VERSION} -n ${NAMESPACE} -o jsonpath='{.status.readyReplicas}' 2>/dev/null || echo "0")
DESIRED_REPLICAS=$(kubectl get deployment ${SERVICE_NAME}-${TARGET_VERSION} -n ${NAMESPACE} -o jsonpath='{.spec.replicas}' 2>/dev/null || echo "0")

if [ "$READY_REPLICAS" != "$DESIRED_REPLICAS" ] || [ "$READY_REPLICAS" == "0" ]; then
    echo "错误: ${TARGET_VERSION}版本未就绪 (Ready: $READY_REPLICAS, Desired: $DESIRED_REPLICAS)"
    exit 1
fi
echo "   ${TARGET_VERSION}版本已就绪 ($READY_REPLICAS/$DESIRED_REPLICAS)"

# 切换Service
echo ""
echo "2. 切换Service到${TARGET_VERSION}版本..."
kubectl patch service ${SERVICE_NAME} -n ${NAMESPACE} \
    -p "{\"spec\":{\"selector\":{\"version\":\"${TARGET_VERSION}\"}}}"

# 验证切换
echo ""
echo "3. 验证切换结果..."
CURRENT_VERSION=$(kubectl get service ${SERVICE_NAME} -n ${NAMESPACE} -o jsonpath='{.spec.selector.version}')
echo "   当前Service指向: $CURRENT_VERSION"

if [ "$CURRENT_VERSION" == "$TARGET_VERSION" ]; then
    echo ""
    echo "========================================"
    echo "切换成功！流量已转向${TARGET_VERSION}版本"
    echo "========================================"
    
    # 可选：缩减旧版本副本数
    read -p "是否将${OTHER_VERSION}版本缩减到0副本? (y/n): " SCALE_DOWN
    if [ "$SCALE_DOWN" == "y" ]; then
        echo "缩减${OTHER_VERSION}版本..."
        kubectl scale deployment ${SERVICE_NAME}-${OTHER_VERSION} -n ${NAMESPACE} --replicas=0
        echo "${OTHER_VERSION}版本已缩减"
    fi
else
    echo "切换失败！请检查配置"
    exit 1
fi
