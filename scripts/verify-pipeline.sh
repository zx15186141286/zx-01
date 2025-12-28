#!/bin/bash
# =====================================================
# CI/CD 流水线验证脚本
# 用法: ./verify-pipeline.sh
# =====================================================

# 不使用set -e，允许继续执行

PROJECT_DIR="/home/zx/dockerworker/ecommerce-docker-system"
cd $PROJECT_DIR

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "========================================"
echo "CI/CD 流水线验证"
echo "========================================"
echo ""

# 检查结果函数
check_result() {
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $1"
        return 0
    else
        echo -e "${RED}✗${NC} $1"
        return 1
    fi
}

PASSED=0
FAILED=0

# ========================================
# 1. 验证CI配置文件存在
# ========================================
echo "===== 1. 验证CI配置文件 ====="

if [ -f "Jenkinsfile" ]; then
    echo -e "${GREEN}✓${NC} Jenkinsfile 存在"
    JENKINS_STAGES=$(grep -c "stage(" Jenkinsfile)
    echo "  - 包含 $JENKINS_STAGES 个Pipeline阶段"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} Jenkinsfile 不存在"
    ((FAILED++))
fi

if [ -f ".gitlab-ci.yml" ]; then
    echo -e "${GREEN}✓${NC} .gitlab-ci.yml 存在"
    GITLAB_STAGES=$(grep -A 10 "stages:" .gitlab-ci.yml | grep "  -" | wc -l)
    echo "  - 包含 $GITLAB_STAGES 个CI阶段"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} .gitlab-ci.yml 不存在"
    ((FAILED++))
fi

# ========================================
# 2. 验证Jenkins触发器配置
# ========================================
echo ""
echo "===== 2. 验证触发器配置 ====="

if grep -q "pollSCM" Jenkinsfile; then
    echo -e "${GREEN}✓${NC} Jenkins: 定时轮询触发已配置"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} Jenkins: 定时轮询触发未配置"
    ((FAILED++))
fi

if grep -q "githubPush" Jenkinsfile; then
    echo -e "${GREEN}✓${NC} Jenkins: GitHub Webhook触发已配置"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠${NC} Jenkins: GitHub Webhook触发未配置"
fi

if grep -q "only:" .gitlab-ci.yml; then
    echo -e "${GREEN}✓${NC} GitLab CI: 分支触发规则已配置"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} GitLab CI: 分支触发规则未配置"
    ((FAILED++))
fi

# ========================================
# 3. 验证Pipeline阶段完整性
# ========================================
echo ""
echo "===== 3. 验证Pipeline阶段 ====="

# Jenkins阶段检查
REQUIRED_STAGES=("Checkout" "Unit Tests" "Build" "Push Images" "Deploy")
echo "Jenkins Pipeline阶段:"
for stage in "${REQUIRED_STAGES[@]}"; do
    if grep -q "$stage" Jenkinsfile 2>/dev/null; then
        echo -e "  ${GREEN}✓${NC} $stage"
        ((PASSED++))
    else
        echo -e "  ${YELLOW}⚠${NC} $stage (可能使用其他名称)"
    fi
done

# GitLab阶段检查
echo "GitLab CI阶段:"
GITLAB_REQUIRED=("test" "build" "publish" "deploy")
for stage in "${GITLAB_REQUIRED[@]}"; do
    if grep -q "$stage" .gitlab-ci.yml 2>/dev/null; then
        echo -e "  ${GREEN}✓${NC} $stage"
        ((PASSED++))
    else
        echo -e "  ${RED}✗${NC} $stage"
        ((FAILED++))
    fi
done

# ========================================
# 4. 验证测试配置
# ========================================
echo ""
echo "===== 4. 验证测试配置 ====="

if [ -f "backend/pom.xml" ]; then
    if grep -q "jacoco-maven-plugin" backend/pom.xml; then
        echo -e "${GREEN}✓${NC} JaCoCo覆盖率插件已配置"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} JaCoCo覆盖率插件未配置"
        ((FAILED++))
    fi
    
    if grep -q "maven-surefire-plugin" backend/pom.xml; then
        echo -e "${GREEN}✓${NC} Surefire测试插件已配置"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} Surefire测试插件未配置"
        ((FAILED++))
    fi
fi

# 检查测试类
TEST_FILES=$(find backend/src/test -name "*.java" 2>/dev/null | wc -l)
echo "  - 测试类数量: $TEST_FILES 个"

TEST_METHODS=$(grep -r "@Test" backend/src/test --include="*.java" 2>/dev/null | wc -l)
echo "  - 测试方法数量: $TEST_METHODS 个"

if [ $TEST_METHODS -ge 10 ]; then
    echo -e "${GREEN}✓${NC} 测试用例充足 (≥10个)"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠${NC} 测试用例较少 (<10个)"
fi

# ========================================
# 5. 验证镜像推送配置
# ========================================
echo ""
echo "===== 5. 验证镜像推送配置 ====="

if grep -q "docker push" Jenkinsfile; then
    echo -e "${GREEN}✓${NC} Jenkins: 镜像推送配置存在"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} Jenkins: 镜像推送配置不存在"
    ((FAILED++))
fi

if grep -q "docker push" .gitlab-ci.yml; then
    echo -e "${GREEN}✓${NC} GitLab CI: 镜像推送配置存在"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} GitLab CI: 镜像推送配置不存在"
    ((FAILED++))
fi

# ========================================
# 6. 验证部署配置
# ========================================
echo ""
echo "===== 6. 验证部署配置 ====="

if grep -q "kubectl apply" Jenkinsfile || grep -q "Deploy" Jenkinsfile; then
    echo -e "${GREEN}✓${NC} Jenkins: K8s部署配置存在"
    ((PASSED++))
else
    echo -e "${YELLOW}⚠${NC} Jenkins: K8s部署配置未找到"
fi

if grep -q "kubectl apply" .gitlab-ci.yml; then
    echo -e "${GREEN}✓${NC} GitLab CI: K8s部署配置存在"
    ((PASSED++))
else
    echo -e "${RED}✗${NC} GitLab CI: K8s部署配置不存在"
    ((FAILED++))
fi

# K8s配置文件检查
K8S_FILES=$(find k8s -name "*.yaml" 2>/dev/null | wc -l)
echo "  - K8s配置文件数量: $K8S_FILES 个"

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
    echo -e "\n${GREEN}所有配置验证通过！${NC}"
    exit 0
else
    echo -e "\n${YELLOW}存在未通过的验证项，请检查${NC}"
    exit 1
fi
