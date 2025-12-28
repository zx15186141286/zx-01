package com.ecommerce;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 商品服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductDTO testProductDTO;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .subtitle("Test Subtitle")
                .categoryId(1L)
                .brand("TestBrand")
                .sku("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .originalPrice(new BigDecimal("129.99"))
                .stock(100)
                .sales(50)
                .status(1)
                .isHot(1)
                .isNew(0)
                .isRecommend(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testProductDTO = ProductDTO.builder()
                .name("Test Product")
                .subtitle("Test Subtitle")
                .categoryId(1L)
                .brand("TestBrand")
                .sku("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .originalPrice(new BigDecimal("129.99"))
                .stock(100)
                .status(1)
                .build();
    }

    @Test
    @DisplayName("创建商品 - 成功")
    void createProduct_Success() {
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.existsById(anyLong())).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        ProductDTO result = productService.createProduct(testProductDTO);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals("TEST-SKU-001", result.getSku());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("创建商品 - SKU已存在")
    void createProduct_SkuExists() {
        when(productRepository.existsBySku(anyString())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> productService.createProduct(testProductDTO));
    }

    @Test
    @DisplayName("创建商品 - 分类不存在")
    void createProduct_CategoryNotExists() {
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.existsById(anyLong())).thenReturn(false);

        assertThrows(RuntimeException.class, () -> productService.createProduct(testProductDTO));
    }

    @Test
    @DisplayName("根据ID查询商品 - 成功")
    void getProductById_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Product", result.getName());
    }

    @Test
    @DisplayName("根据ID查询商品 - 不存在")
    void getProductById_NotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.getProductById(99L));
    }

    @Test
    @DisplayName("更新商品 - 成功")
    void updateProduct_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        testProductDTO.setName("Updated Product");
        ProductDTO result = productService.updateProduct(1L, testProductDTO);

        assertNotNull(result);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("删除商品 - 成功")
    void deleteProduct_Success() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        assertDoesNotThrow(() -> productService.deleteProduct(1L));
        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("删除商品 - 不存在")
    void deleteProduct_NotFound() {
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> productService.deleteProduct(99L));
    }

    @Test
    @DisplayName("分页查询商品")
    void getProducts_Success() {
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productRepository.findAll(any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getProducts(0, 10, "createdAt", "desc");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertFalse(result.getContent().isEmpty());
    }

    @Test
    @DisplayName("获取热门商品")
    void getHotProducts_Success() {
        when(productRepository.findByIsHotAndStatusOrderBySalesDesc(1, 1))
                .thenReturn(Arrays.asList(testProduct));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getHotProducts();

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("更新商品状态")
    void updateProductStatus_Success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        ProductDTO result = productService.updateProductStatus(1L, 0);

        assertNotNull(result);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("根据SKU查询商品 - 成功")
    void getProductBySku_Success() {
        when(productRepository.findBySku("TEST-SKU-001")).thenReturn(Optional.of(testProduct));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        ProductDTO result = productService.getProductBySku("TEST-SKU-001");

        assertNotNull(result);
        assertEquals("TEST-SKU-001", result.getSku());
    }

    @Test
    @DisplayName("根据SKU查询商品 - 不存在")
    void getProductBySku_NotFound() {
        when(productRepository.findBySku("NOT-EXIST")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.getProductBySku("NOT-EXIST"));
    }

    @Test
    @DisplayName("根据分类查询商品 - 无子分类")
    void getProductsByCategory_NoSubCategories() {
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(1L, 1))
                .thenReturn(java.util.Collections.emptyList());
        when(productRepository.findByCategoryId(eq(1L), any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getProductsByCategory(1L, 0, 10, "createdAt", "desc");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    @DisplayName("根据分类查询商品 - 有子分类")
    void getProductsByCategory_WithSubCategories() {
        com.ecommerce.entity.Category subCategory = com.ecommerce.entity.Category.builder()
                .id(2L)
                .name("子分类")
                .parentId(1L)
                .status(1)
                .build();
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(1L, 1))
                .thenReturn(Arrays.asList(subCategory));
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(2L, 1))
                .thenReturn(java.util.Collections.emptyList());
        when(productRepository.findByCategoryIdIn(anyList(), any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getProductsByCategory(1L, 0, 10, "price", "asc");

        assertNotNull(result);
    }

    @Test
    @DisplayName("搜索商品")
    void searchProducts_Success() {
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productRepository.searchByKeyword(anyString(), any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.searchProducts("test", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    @DisplayName("获取新品")
    void getNewProducts_Success() {
        when(productRepository.findByIsNewAndStatusOrderByCreatedAtDesc(1, 1))
                .thenReturn(Arrays.asList(testProduct));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getNewProducts();

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("获取推荐商品")
    void getRecommendProducts_Success() {
        when(productRepository.findByIsRecommendAndStatus(1, 1))
                .thenReturn(Arrays.asList(testProduct));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getRecommendProducts();

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("更新商品 - SKU冲突")
    void updateProduct_SkuConflict() {
        Product existingProduct = Product.builder()
                .id(1L)
                .sku("OLD-SKU")
                .build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsBySku("NEW-SKU")).thenReturn(true);

        ProductDTO updateDTO = ProductDTO.builder()
                .sku("NEW-SKU")
                .build();

        assertThrows(RuntimeException.class, () -> productService.updateProduct(1L, updateDTO));
    }

    @Test
    @DisplayName("更新商品 - 不存在")
    void updateProduct_NotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.updateProduct(99L, testProductDTO));
    }

    @Test
    @DisplayName("更新商品状态 - 商品不存在")
    void updateProductStatus_NotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.updateProductStatus(99L, 0));
    }

    @Test
    @DisplayName("分页查询 - 升序排序")
    void getProducts_AscendingSort() {
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(productRepository.findAll(any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getProducts(0, 10, "price", "asc");

        assertNotNull(result);
    }

    @Test
    @DisplayName("根据分类查询 - 无效排序字段使用默认值")
    void getProductsByCategory_InvalidSortField() {
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(1L, 1))
                .thenReturn(java.util.Collections.emptyList());
        when(productRepository.findByCategoryId(eq(1L), any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getProductsByCategory(1L, 0, 10, "invalid_field", "desc");

        assertNotNull(result);
    }

    @Test
    @DisplayName("根据分类查询 - null排序字段")
    void getProductsByCategory_NullSortField() {
        Page<Product> productPage = new PageImpl<>(Arrays.asList(testProduct));
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(1L, 1))
                .thenReturn(java.util.Collections.emptyList());
        when(productRepository.findByCategoryId(eq(1L), any(PageRequest.class))).thenReturn(productPage);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        var result = productService.getProductsByCategory(1L, 0, 10, null, "desc");

        assertNotNull(result);
    }

    @Test
    @DisplayName("创建商品 - 默认值设置")
    void createProduct_DefaultValues() {
        ProductDTO dto = ProductDTO.builder()
                .name("Test")
                .sku("SKU-NEW")
                .categoryId(1L)
                .price(new BigDecimal("100"))
                .build();
        
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.existsById(anyLong())).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        ProductDTO result = productService.createProduct(dto);

        assertNotNull(result);
    }
}
