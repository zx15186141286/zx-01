#!/bin/bash
# =====================================================
# 集成测试脚本
# 用法: ./integration-test.sh
# =====================================================

BASE_URL="${BASE_URL:-http://localhost}"
API_URL="${API_URL:-http://localhost:8080/api}"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASSED=0
FAILED=0

# 测试端点函数
test_endpoint() {
    local name=$1
    local url=$2
    local expected_code=${3:-200}
    
    response=$(curl -s -o /dev/null -w "%{http_code}" --connect-timeout 5 "$url" 2>/dev/null)
    
    if [ "$response" == "$expected_code" ]; then
        echo -e "${GREEN}✓${NC} $name (HTTP $response)"
        ((PASSED++))
        return 0
    else
        echo -e "${RED}✗${NC} $name (期望: $expected_code, 实际: $response)"
        ((FAILED++))
        return 1
    fi
}

echo "========================================"
echo "集成测试"
echo "========================================"
echo "前端URL: $BASE_URL"
echo "API URL: $API_URL"
echo ""

# ========================================
# 1. 健康检查测试
# ========================================
echo "===== 1. 健康检查测试 ====="
test_endpoint "前端健康检查" "$BASE_URL/health"
test_endpoint "后端健康检查" "$API_URL/actuator/health"

# ========================================
# 2. 前端页面测试
# ========================================
echo ""
echo "===== 2. 前端页面测试 ====="
test_endpoint "首页" "$BASE_URL/"
test_endpoint "商品详情页" "$BASE_URL/detail.html"
test_endpoint "CSS样式" "$BASE_URL/css/style.css"
test_endpoint "JS脚本" "$BASE_URL/js/app.js"

# ========================================
# 3. API接口测试
# ========================================
echo ""
echo "===== 3. API接口测试 ====="
test_endpoint "商品列表" "$API_URL/products"
test_endpoint "热门商品" "$API_URL/products/hot"
test_endpoint "新品列表" "$API_URL/products/new"
test_endpoint "推荐商品" "$API_URL/products/recommend"
test_endpoint "分类列表" "$API_URL/categories"
test_endpoint "商品搜索" "$API_URL/products/search?keyword=手机"

# ========================================
# 4. API文档测试
# ========================================
echo ""
echo "===== 4. API文档测试 ====="
test_endpoint "Swagger UI" "$API_URL/swagger-ui.html" 302
test_endpoint "OpenAPI文档" "$API_URL/v3/api-docs"

# ========================================
# 5. 监控端点测试
# ========================================
echo ""
echo "===== 5. 监控端点测试 ====="
test_endpoint "Actuator Info" "$API_URL/actuator/info"
test_endpoint "Actuator Metrics" "$API_URL/actuator/metrics"
test_endpoint "Prometheus指标" "$API_URL/actuator/prometheus"

# ========================================
# 6. CRUD操作测试
# ========================================
echo ""
echo "===== 6. CRUD操作测试 ====="

# 创建商品
SKU="TEST-$(date +%s)"
echo "测试创建商品 (SKU: $SKU)..."
CREATE_RESPONSE=$(curl -s -X POST "$API_URL/products" \
    -H "Content-Type: application/json" \
    -d "{
        \"name\": \"集成测试商品\",
        \"subtitle\": \"自动化测试创建\",
        \"categoryId\": 1,
        \"sku\": \"$SKU\",
        \"price\": 99.99,
        \"stock\": 100,
        \"status\": 1
    }" 2>/dev/null)

PRODUCT_ID=$(echo $CREATE_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if [ ! -z "$PRODUCT_ID" ] && [ "$PRODUCT_ID" != "null" ]; then
    echo -e "${GREEN}✓${NC} 创建商品成功 (ID: $PRODUCT_ID)"
    ((PASSED++))
    
    # 查询商品
    test_endpoint "查询商品详情" "$API_URL/products/$PRODUCT_ID"
    
    # 更新商品
    UPDATE_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X PUT "$API_URL/products/$PRODUCT_ID" \
        -H "Content-Type: application/json" \
        -d "{
            \"name\": \"集成测试商品-已更新\",
            \"subtitle\": \"自动化测试更新\",
            \"categoryId\": 1,
            \"sku\": \"$SKU-UPDATED\",
            \"price\": 199.99,
            \"stock\": 50,
            \"status\": 1
        }" 2>/dev/null)
    if [ "$UPDATE_CODE" == "200" ]; then
        echo -e "${GREEN}✓${NC} 更新商品成功"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} 更新商品失败 (HTTP $UPDATE_CODE)"
        ((FAILED++))
    fi
    
    # 删除商品
    DELETE_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$API_URL/products/$PRODUCT_ID" 2>/dev/null)
    if [ "$DELETE_CODE" == "200" ]; then
        echo -e "${GREEN}✓${NC} 删除商品成功"
        ((PASSED++))
    else
        echo -e "${RED}✗${NC} 删除商品失败 (HTTP $DELETE_CODE)"
        ((FAILED++))
    fi
else
    echo -e "${RED}✗${NC} 创建商品失败"
    echo "  响应: $CREATE_RESPONSE"
    ((FAILED++))
fi

# ========================================
# 汇总
# ========================================
echo ""
echo "========================================"
echo "测试结果汇总"
echo "========================================"
echo -e "通过: ${GREEN}$PASSED${NC}"
echo -e "失败: ${RED}$FAILED${NC}"
TOTAL=$((PASSED + FAILED))
if [ $TOTAL -gt 0 ]; then
    RATE=$((PASSED * 100 / TOTAL))
    echo "通过率: $RATE%"
fi

if [ $FAILED -eq 0 ]; then
    echo -e "\n${GREEN}所有集成测试通过！${NC}"
    exit 0
else
    echo -e "\n${RED}存在失败的测试用例${NC}"
    exit 1
fi
