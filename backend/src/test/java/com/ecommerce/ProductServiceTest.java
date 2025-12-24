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
}
