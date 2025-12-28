#!/bin/bash
# =====================================================
# 覆盖率检查脚本
# 用法: ./check-coverage.sh
# =====================================================

JACOCO_CSV="/home/zx/dockerworker/ecommerce-docker-system/backend/target/site/jacoco/jacoco.csv"

if [ ! -f "$JACOCO_CSV" ]; then
    echo "错误: 覆盖率报告不存在"
    echo "请先运行: docker run --rm -v \$(pwd)/backend:/app -v maven-repo:/root/.m2 -w /app maven:3.9-eclipse-temurin-17-alpine mvn test jacoco:report -B"
    exit 1
fi

echo "========================================"
echo "代码覆盖率报告"
echo "========================================"

# 解析CSV并计算总覆盖率
awk -F',' '
NR > 1 {
    total_inst += $4 + $5
    covered_inst += $5
    total_branch += $6 + $7
    covered_branch += $7
    total_line += $8 + $9
    covered_line += $9
    total_method += $12 + $13
    covered_method += $13
    total_class += $14 + $15
    covered_class += $15
}
END {
    if (total_inst > 0) inst_cov = covered_inst / total_inst * 100
    if (total_branch > 0) branch_cov = covered_branch / total_branch * 100
    if (total_line > 0) line_cov = covered_line / total_line * 100
    if (total_method > 0) method_cov = covered_method / total_method * 100
    if (total_class > 0) class_cov = covered_class / total_class * 100
    
    printf "\n%-20s %10s %10s %10s\n", "覆盖类型", "已覆盖", "总数", "覆盖率"
    printf "%-20s %10s %10s %10s\n", "--------", "------", "----", "------"
    printf "%-20s %10d %10d %9.1f%%\n", "指令(Instructions)", covered_inst, total_inst, inst_cov
    printf "%-20s %10d %10d %9.1f%%\n", "分支(Branches)", covered_branch, total_branch, branch_cov
    printf "%-20s %10d %10d %9.1f%%\n", "行(Lines)", covered_line, total_line, line_cov
    printf "%-20s %10d %10d %9.1f%%\n", "方法(Methods)", covered_method, total_method, method_cov
    printf "%-20s %10d %10d %9.1f%%\n", "类(Classes)", covered_class, total_class, class_cov
    
    printf "\n========================================\n"
    printf "总体行覆盖率: %.1f%%\n", line_cov
    printf "========================================\n"
    
    if (line_cov >= 80) {
        printf "\n\033[0;32m✓ 覆盖率达标 (≥80%%)\033[0m\n"
        exit 0
    } else if (line_cov >= 60) {
        printf "\n\033[1;33m⚠ 覆盖率良好但未达优秀标准 (60%%-80%%)\033[0m\n"
        exit 0
    } else {
        printf "\n\033[0;31m✗ 覆盖率不足 (<60%%)\033[0m\n"
        exit 1
    }
}
' "$JACOCO_CSV"
