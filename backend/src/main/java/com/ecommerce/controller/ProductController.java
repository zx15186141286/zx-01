package com.ecommerce.controller;

import com.ecommerce.dto.ApiResponse;
import com.ecommerce.dto.PageResponse;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.service.ProductService;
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
 * 商品管理RESTful API控制器
 * 提供商品的增删改查接口
 */
@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "商品管理", description = "商品的增删改查接口")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductController {

    private final ProductService productService;

    /**
     * 创建商品
     */
    @PostMapping
    @Operation(summary = "创建商品", description = "创建新商品")
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(
            @Valid @RequestBody ProductDTO productDTO) {
        log.info("POST /products - Creating product: {}", productDTO.getName());
        try {
            ProductDTO created = productService.createProduct(productDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("商品创建成功", created));
        } catch (Exception e) {
            log.error("Failed to create product", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 根据ID查询商品
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询商品详情", description = "根据商品ID查询商品详细信息")
    public ResponseEntity<ApiResponse<ProductDTO>> getProduct(
            @Parameter(description = "商品ID") @PathVariable Long id) {
        log.info("GET /products/{} - Fetching product", id);
        try {
            ProductDTO product = productService.getProductById(id);
            return ResponseEntity.ok(ApiResponse.success(product));
        } catch (Exception e) {
            log.error("Product not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 根据SKU查询商品
     */
    @GetMapping("/sku/{sku}")
    @Operation(summary = "根据SKU查询商品", description = "根据商品SKU编码查询商品")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductBySku(
            @Parameter(description = "商品SKU") @PathVariable String sku) {
        log.info("GET /products/sku/{} - Fetching product by SKU", sku);
        try {
            ProductDTO product = productService.getProductBySku(sku);
            return ResponseEntity.ok(ApiResponse.success(product));
        } catch (Exception e) {
            log.error("Product not found by SKU: {}", sku);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * 更新商品
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新商品", description = "根据商品ID更新商品信息")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        log.info("PUT /products/{} - Updating product", id);
        try {
            ProductDTO updated = productService.updateProduct(id, productDTO);
            return ResponseEntity.ok(ApiResponse.success("商品更新成功", updated));
        } catch (Exception e) {
            log.error("Failed to update product: {}", id, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品", description = "根据商品ID删除商品")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @Parameter(description = "商品ID") @PathVariable Long id) {
        log.info("DELETE /products/{} - Deleting product", id);
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponse.success("商品删除成功", null));
        } catch (Exception e) {
            log.error("Failed to delete product: {}", id, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }

    /**
     * 分页查询商品列表
     */
    @GetMapping
    @Operation(summary = "分页查询商品", description = "分页获取商品列表")
    public ResponseEntity<ApiResponse<PageResponse<ProductDTO>>> getProducts(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String direction) {
        log.info("GET /products - page={}, size={}, sortBy={}, direction={}", page, size, sortBy, direction);
        PageResponse<ProductDTO> products = productService.getProducts(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 根据分类查询商品
     */
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "根据分类查询商品", description = "根据分类ID分页查询商品")
    public ResponseEntity<ApiResponse<PageResponse<ProductDTO>>> getProductsByCategory(
            @Parameter(description = "分类ID") @PathVariable Long categoryId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String direction) {
        log.info("GET /products/category/{} - page={}, size={}, sortBy={}, direction={}", categoryId, page, size, sortBy, direction);
        PageResponse<ProductDTO> products = productService.getProductsByCategory(categoryId, page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 搜索商品
     */
    @GetMapping("/search")
    @Operation(summary = "搜索商品", description = "根据关键词搜索商品")
    public ResponseEntity<ApiResponse<PageResponse<ProductDTO>>> searchProducts(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        log.info("GET /products/search - keyword={}, page={}, size={}", keyword, page, size);
        PageResponse<ProductDTO> products = productService.searchProducts(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 获取热门商品
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门商品", description = "获取热门商品列表")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getHotProducts() {
        log.info("GET /products/hot");
        List<ProductDTO> products = productService.getHotProducts();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 获取新品
     */
    @GetMapping("/new")
    @Operation(summary = "获取新品", description = "获取新品列表")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getNewProducts() {
        log.info("GET /products/new");
        List<ProductDTO> products = productService.getNewProducts();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 获取推荐商品
     */
    @GetMapping("/recommend")
    @Operation(summary = "获取推荐商品", description = "获取推荐商品列表")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getRecommendProducts() {
        log.info("GET /products/recommend");
        List<ProductDTO> products = productService.getRecommendProducts();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * 更新商品状态
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "更新商品状态", description = "更新商品上架/下架状态")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProductStatus(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @Parameter(description = "状态：0下架 1上架") @RequestParam Integer status) {
        log.info("PATCH /products/{}/status - status={}", id, status);
        try {
            ProductDTO updated = productService.updateProductStatus(id, status);
            return ResponseEntity.ok(ApiResponse.success("状态更新成功", updated));
        } catch (Exception e) {
            log.error("Failed to update product status: {}", id, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.badRequest(e.getMessage()));
        }
    }
}
