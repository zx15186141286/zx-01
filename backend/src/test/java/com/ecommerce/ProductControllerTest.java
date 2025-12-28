package com.ecommerce;

import com.ecommerce.controller.ProductController;
import com.ecommerce.dto.PageResponse;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 商品控制器单元测试
 * 使用MockMvc独立模式，不加载Spring上下文
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class ProductControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private ProductDTO testProductDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
        objectMapper = new ObjectMapper();
        
        testProductDTO = ProductDTO.builder()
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
                .build();
    }

    @Test
    @DisplayName("POST /products - 创建商品")
    void createProduct() throws Exception {
        when(productService.createProduct(any(ProductDTO.class))).thenReturn(testProductDTO);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Test Product"));
    }

    @Test
    @DisplayName("GET /products/{id} - 查询商品详情")
    void getProduct() throws Exception {
        when(productService.getProductById(1L)).thenReturn(testProductDTO);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Test Product"));
    }

    @Test
    @DisplayName("GET /products/{id} - 商品不存在")
    void getProduct_NotFound() throws Exception {
        when(productService.getProductById(99L)).thenThrow(new RuntimeException("商品不存在: 99"));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("PUT /products/{id} - 更新商品")
    void updateProduct() throws Exception {
        when(productService.updateProduct(eq(1L), any(ProductDTO.class))).thenReturn(testProductDTO);

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("商品更新成功"));
    }

    @Test
    @DisplayName("DELETE /products/{id} - 删除商品")
    void deleteProduct() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("商品删除成功"));
    }

    @Test
    @DisplayName("GET /products - 分页查询商品")
    void getProducts() throws Exception {
        PageResponse<ProductDTO> pageResponse = PageResponse.<ProductDTO>builder()
                .content(Arrays.asList(testProductDTO))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .first(true)
                .last(true)
                .build();

        when(productService.getProducts(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/products")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /products/hot - 获取热门商品")
    void getHotProducts() throws Exception {
        when(productService.getHotProducts()).thenReturn(Arrays.asList(testProductDTO));

        mockMvc.perform(get("/products/hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /products/search - 搜索商品")
    void searchProducts() throws Exception {
        PageResponse<ProductDTO> pageResponse = PageResponse.<ProductDTO>builder()
                .content(Collections.emptyList())
                .page(0)
                .size(10)
                .totalElements(0)
                .totalPages(0)
                .first(true)
                .last(true)
                .build();

        when(productService.searchProducts(anyString(), anyInt(), anyInt()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/products/search")
                        .param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("GET /products/new - 获取新品")
    void getNewProducts() throws Exception {
        when(productService.getNewProducts()).thenReturn(Arrays.asList(testProductDTO));

        mockMvc.perform(get("/products/new"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
