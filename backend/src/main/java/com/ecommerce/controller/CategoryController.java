package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类RESTful API控制器
 */
@Slf4j
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Tag(name = "分类管理", description = "商品分类的增删改查接口")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 创建分类
     */
    @PostMapping
    @Operation(summary = "创建分类", description = "创建新的商品分类")
    public ResponseEntity<ApiResponse<CategoryDTO>> createCategory(
            @Valid @RequestBody CategoryDTO categoryDTO) {
        log.info("POST /categories - Creating category: {}", categoryDTO.getName());
        try {
            CategoryDTO created = categoryService.createCategory(categoryDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("分类创建成功", created));
        } catch (Exception e) {
            log.error("Failed to create category", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询分类详情", description = "根据分类ID查询分类详细信息")
    public ResponseEntity<ApiResponse<CategoryDTO>> getCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("GET /categories/{}", id);
        try {
            CategoryDTO category = categoryService.getCategoryById(id);
            return ResponseEntity.ok(ApiResponse.success(category));
        } catch (Exception e) {
            log.error("Category not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "根据分类ID更新分类信息")
    public ResponseEntity<ApiResponse<CategoryDTO>> updateCategory(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        log.info("PUT /categories/{}", id);
        try {
            CategoryDTO updated = categoryService.updateCategory(id, categoryDTO);
            return ResponseEntity.ok(ApiResponse.success("分类更新成功", updated));
        } catch (Exception e) {
            log.error("Failed to update category: {}", id, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "根据分类ID删除分类")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("DELETE /categories/{}", id);
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(ApiResponse.success("分类删除成功", null));
        } catch (Exception e) {
            log.error("Failed to delete category: {}", id, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 查询所有分类
     */
    @GetMapping
    @Operation(summary = "查询所有分类", description = "获取所有启用的分类列表")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getAllCategories() {
        log.info("GET /categories");
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    /**
     * 查询顶级分类
     */
    @GetMapping("/top")
    @Operation(summary = "查询顶级分类", description = "获取所有顶级分类")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getTopCategories() {
        log.info("GET /categories/top");
        List<CategoryDTO> categories = categoryService.getTopCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    /**
     * 查询子分类
     */
    @GetMapping("/{parentId}/children")
    @Operation(summary = "查询子分类", description = "根据父分类ID查询子分类列表")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getSubCategories(
            @Parameter(description = "父分类ID") @PathVariable Long parentId) {
        log.info("GET /categories/{}/children", parentId);
        List<CategoryDTO> categories = categoryService.getSubCategories(parentId);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    /**
     * 查询分类树
     */
    @GetMapping("/{id}/tree")
    @Operation(summary = "查询分类树", description = "获取指定分类及其子分类树结构")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getCategoryTree(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        log.info("GET /categories/{}/tree", id);
        List<CategoryDTO> categories = categoryService.getCategoryTree(id);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
}
