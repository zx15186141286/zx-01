#!/bin/bash
# =====================================================
# K8s 部署验证脚本
# 用法: ./verify-k8s.sh
# =====================================================

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASSED=0
FAILED=0

echo "========================================"
echo "K8s 部署验证"
echo "========================================"

# 检查kubectl
echo ""
echo "===== 1. 环境检查 ====="
if command -v kubectl &> /dev/null; then
    echo -e "${GREEN}✓${NC} kubectl 已安装"
    kubectl version --client --short 2>/dev/null || kubectl version --client
    ((PASSED++))
else
    echo -e "${RED}✗${NC} kubectl 未安装"
    ((FAILED++))
    echo "请先安装kubectl: https://kubernetes.io/docs/tasks/tools/"
fi

# 检查集群连接
echo ""
if kubectl cluster-info &>/dev/null; then
    echo -e "${GREEN}✓${NC} K8s集群连接正常"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} 无法连接K8s集群"
    ((FAILED++))
    echo "请确保集群可用，或使用 minikube start 启动本地集群"
fi

# ========================================
# 2. K8s配置文件检查
# ========================================
echo ""
echo "===== 2. K8s配置文件检查 ====="

K8S_DIR="/home/zx/dockerworker/ecommerce-docker-system/k8s"

REQUIRED_FILES=(
    "base/namespace.yaml"
    "base/configmap.yaml"
    "base/secret.yaml"
    "base/database.yaml"
    "base/backend.yaml"
    "base/frontend.yaml"
    "base/hpa.yaml"
    "base/kustomization.yaml"
)

for file in "${REQUIRED_FILES[@]}"; do
    if [ -f "$K8S_DIR/$file" ]; then
        echo -e "${GREEN}✓${NC} $file"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} $file 不存在"
        ((FAILED++))
    fi
done

# 检查蓝绿/金丝雀部署配置
echo ""
echo "高级部署配置:"
for file in "base/blue-green-deployment.yaml" "base/canary-deployment.yaml"; do
    if [ -f "$K8S_DIR/$file" ]; then
        echo -e "${GREEN}✓${NC} $file"
        ((PASSED++))
    else
        echo -e "${YELLOW}⚠${NC} $file 不存在"
    fi
done

# ========================================
# 3. 部署到K8s
# ========================================
echo ""
echo "===== 3. 部署验证 ====="

if kubectl cluster-info &>/dev/null; then
    # 使用Kustomize部署
    echo "部署命名空间..."
    kubectl apply -f $K8S_DIR/base/namespace.yaml 2>&1 && echo -e "${GREEN}✓${NC} 命名空间创建成功" || echo -e "${RED}✗${NC} 命名空间创建失败"
    
    echo "部署ConfigMap和Secret..."
    kubectl apply -f $K8S_DIR/base/configmap.yaml 2>&1
    kubectl apply -f $K8S_DIR/base/secret.yaml 2>&1
    
    echo "部署数据库..."
    kubectl apply -f $K8S_DIR/base/database.yaml 2>&1
    
    echo "等待数据库就绪..."
    kubectl wait --for=condition=available --timeout=120s deployment/ecommerce-database -n ecommerce 2>&1 || true
    
    echo "部署后端..."
    kubectl apply -f $K8S_DIR/base/backend.yaml 2>&1
    
    echo "部署前端..."
    kubectl apply -f $K8S_DIR/base/frontend.yaml 2>&1
    
    echo "部署HPA..."
    kubectl apply -f $K8S_DIR/base/hpa.yaml 2>&1
    
    # 等待部署完成
    echo ""
    echo "等待所有Deployment就绪..."
    kubectl wait --for=condition=available --timeout=300s deployment --all -n ecommerce 2>&1
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓${NC} 所有Deployment部署成功"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} 部署超时或失败"
        ((FAILED++))
    fi
else
    echo -e "${YELLOW}⚠${NC} 跳过部署验证（无K8s集群）"
fi

# ========================================
# 4. 服务状态检查
# ========================================
echo ""
echo "===== 4. 服务状态 ====="

if kubectl cluster-info &>/dev/null; then
    echo "Pods状态:"
    kubectl get pods -n ecommerce -o wide 2>&1
    
    echo ""
    echo "Services状态:"
    kubectl get svc -n ecommerce 2>&1
    
    echo ""
    echo "Deployments状态:"
    kubectl get deployments -n ecommerce 2>&1
    
    echo ""
    echo "HPA状态:"
    kubectl get hpa -n ecommerce 2>&1
    
    # 检查Pod是否Running
    RUNNING_PODS=$(kubectl get pods -n ecommerce --field-selector=status.phase=Running 2>/dev/null | grep -c Running || echo 0)
    echo ""
    echo "Running状态的Pod数量: $RUNNING_PODS"
    
    if [ "$RUNNING_PODS" -ge 3 ]; then
        echo -e "${GREEN}✓${NC} 核心服务运行正常"
        ((PASSED++))
    else
        echo -e "${YELLOW}⚠${NC} 部分服务可能未就绪"
    fi
else
    echo -e "${YELLOW}⚠${NC} 跳过状态检查（无K8s集群）"
fi

# ========================================
# 5. 服务访问验证
# ========================================
echo ""
echo "===== 5. 服务访问验证 ====="

if kubectl cluster-info &>/dev/null; then
    # 获取服务端口
    echo "设置端口转发..."
    kubectl port-forward svc/ecommerce-frontend 8080:80 -n ecommerce &
    PF_PID=$!
    sleep 5
    
    # 测试访问
    if curl -sf http://localhost:8080/health &>/dev/null; then
        echo -e "${GREEN}✓${NC} 前端服务可访问"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} 前端服务不可访问"
        ((FAILED++))
    fi
    
    # 停止端口转发
    kill $PF_PID 2>/dev/null
else
    echo -e "${YELLOW}⚠${NC} 跳过访问验证（无K8s集群）"
fi

# ========================================
# 汇总
# ========================================
echo ""
echo "========================================"
echo "验证结果汇总"
echo "========================================"
echo -e "通过: ${GREEN}$PASSED${NC}"
echo -e "失败: ${RED}$FAILED${NC}"

if [ $FAILED -eq 0 ]; then
    echo -e "\n${GREEN}K8s部署验证通过！${NC}"
    exit 0
else
    echo -e "\n${YELLOW}部分验证项未通过${NC}"
    exit 1
fi
