package com.ecommerce.service;

import com.ecommerce.dto.PageResponse;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务层
 * 提供商品的增删改查业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 创建商品
     */
    @Transactional
    public ProductDTO createProduct(ProductDTO dto) {
        log.info("Creating product: {}", dto.getName());

        // 检查SKU是否已存在
        if (productRepository.existsBySku(dto.getSku())) {
            throw new RuntimeException("SKU已存在: " + dto.getSku());
        }

        // 检查分类是否存在
        if (!categoryRepository.existsById(dto.getCategoryId())) {
            throw new RuntimeException("分类不存在: " + dto.getCategoryId());
        }

        Product product = convertToEntity(dto);
        product = productRepository.save(product);

        log.info("Product created with id: {}", product.getId());
        return convertToDTO(product);
    }

    /**
     * 根据ID查询商品
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在: " + id));
        return convertToDTO(product);
    }

    /**
     * 根据SKU查询商品
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("商品不存在: " + sku));
        return convertToDTO(product);
    }

    /**
     * 更新商品
     */
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        log.info("Updating product: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在: " + id));

        // 检查SKU是否冲突
        if (!product.getSku().equals(dto.getSku()) && productRepository.existsBySku(dto.getSku())) {
            throw new RuntimeException("SKU已存在: " + dto.getSku());
        }

        updateEntityFromDTO(product, dto);
        product = productRepository.save(product);

        log.info("Product updated: {}", id);
        return convertToDTO(product);
    }

    /**
     * 删除商品
     */
    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product: {}", id);
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("商品不存在: " + id);
        }
        productRepository.deleteById(id);
        log.info("Product deleted: {}", id);
    }

    /**
     * 分页查询商品
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductDTO> getProducts(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Product> productPage = productRepository.findAll(pageable);
        return convertToPageResponse(productPage);
    }

    /**
     * 根据分类查询商品
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductDTO> getProductsByCategory(Long categoryId, int page, int size, String sortBy, String direction) {
        // 验证排序字段，防止注入攻击
        String validSortBy = isValidSortField(sortBy) ? sortBy : "createdAt";
        Sort sort = direction.equalsIgnoreCase("desc") 
                ? Sort.by(validSortBy).descending() 
                : Sort.by(validSortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // 获取分类及其所有子分类的ID
        List<Long> categoryIds = getAllSubCategoryIds(categoryId);
        
        // 如果分类下没有子分类，只查询该分类下的商品
        if (categoryIds.size() == 1) {
            Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);
            return convertToPageResponse(productPage);
        } else {
            // 查询分类及其所有子分类下的商品
            Page<Product> productPage = productRepository.findByCategoryIdIn(categoryIds, pageable);
            return convertToPageResponse(productPage);
        }
    }
    
    /**
     * 验证排序字段是否有效
     */
    private boolean isValidSortField(String field) {
        if (field == null) return false;
        return field.equals("createdAt") || field.equals("price") || field.equals("sales");
    }
    
    /**
     * 获取分类及其所有子分类的ID列表
     */
    private List<Long> getAllSubCategoryIds(Long categoryId) {
        // 首先获取直接子分类
        List<Long> subCategoryIds = categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(categoryId, 1)
                .stream()
                .map(Category::getId)
                .collect(Collectors.toList());
        
        // 递归获取所有子分类的ID
        List<Long> allIds = new java.util.ArrayList<>();
        allIds.add(categoryId); // 添加当前分类ID
        allIds.addAll(subCategoryIds);
        
        // 递归处理每个子分类
        for (Long subId : subCategoryIds) {
            allIds.addAll(getAllSubCategoryIds(subId));
        }
        
        return allIds;
    }

    /**
     * 搜索商品
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductDTO> searchProducts(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage = productRepository.searchByKeyword(keyword, pageable);
        return convertToPageResponse(productPage);
    }

    /**
     * 查询热门商品
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getHotProducts() {
        return productRepository.findByIsHotAndStatusOrderBySalesDesc(1, 1)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查询新品
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getNewProducts() {
        return productRepository.findByIsNewAndStatusOrderByCreatedAtDesc(1, 1)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查询推荐商品
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getRecommendProducts() {
        return productRepository.findByIsRecommendAndStatus(1, 1)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 更新商品状态
     */
    @Transactional
    public ProductDTO updateProductStatus(Long id, Integer status) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在: " + id));
        product.setStatus(status);
        product = productRepository.save(product);
        return convertToDTO(product);
    }

    // ===== 转换方法 =====

    private Product convertToEntity(ProductDTO dto) {
        return Product.builder()
                .name(dto.getName())
                .subtitle(dto.getSubtitle())
                .categoryId(dto.getCategoryId())
                .brand(dto.getBrand())
                .sku(dto.getSku())
                .price(dto.getPrice())
                .originalPrice(dto.getOriginalPrice())
                .stock(dto.getStock() != null ? dto.getStock() : 0)
                .sales(0)
                .mainImage(dto.getMainImage())
                .subImages(dto.getSubImages())
                .description(dto.getDescription())
                .specifications(dto.getSpecifications())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .isHot(dto.getIsHot() != null ? dto.getIsHot() : 0)
                .isNew(dto.getIsNew() != null ? dto.getIsNew() : 0)
                .isRecommend(dto.getIsRecommend() != null ? dto.getIsRecommend() : 0)
                .build();
    }

    private void updateEntityFromDTO(Product product, ProductDTO dto) {
        product.setName(dto.getName());
        product.setSubtitle(dto.getSubtitle());
        product.setCategoryId(dto.getCategoryId());
        product.setBrand(dto.getBrand());
        product.setSku(dto.getSku());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        if (dto.getStock() != null) product.setStock(dto.getStock());
        product.setMainImage(dto.getMainImage());
        product.setSubImages(dto.getSubImages());
        product.setDescription(dto.getDescription());
        product.setSpecifications(dto.getSpecifications());
        if (dto.getStatus() != null) product.setStatus(dto.getStatus());
        if (dto.getIsHot() != null) product.setIsHot(dto.getIsHot());
        if (dto.getIsNew() != null) product.setIsNew(dto.getIsNew());
        if (dto.getIsRecommend() != null) product.setIsRecommend(dto.getIsRecommend());
    }

    private ProductDTO convertToDTO(Product product) {
        String categoryName = categoryRepository.findById(product.getCategoryId())
                .map(c -> c.getName())
                .orElse("");

        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .subtitle(product.getSubtitle())
                .categoryId(product.getCategoryId())
                .categoryName(categoryName)
                .brand(product.getBrand())
                .sku(product.getSku())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .stock(product.getStock())
                .sales(product.getSales())
                .mainImage(product.getMainImage())
                .subImages(product.getSubImages())
                .description(product.getDescription())
                .specifications(product.getSpecifications())
                .status(product.getStatus())
                .isHot(product.getIsHot())
                .isNew(product.getIsNew())
                .isRecommend(product.getIsRecommend())
                .createdAt(product.getCreatedAt() != null ? product.getCreatedAt().format(FORMATTER) : null)
                .updatedAt(product.getUpdatedAt() != null ? product.getUpdatedAt().format(FORMATTER) : null)
                .build();
    }

    private PageResponse<ProductDTO> convertToPageResponse(Page<Product> page) {
        List<ProductDTO> content = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return PageResponse.<ProductDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}
