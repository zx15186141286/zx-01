package com.ecommerce;

import com.ecommerce.controller.CategoryController;
import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.service.CategoryService;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CategoryController 单元测试
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class CategoryControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private CategoryDTO testCategoryDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoryController).build();
        objectMapper = new ObjectMapper();

        testCategoryDTO = CategoryDTO.builder()
                .id(1L)
                .name("电子产品")
                .parentId(0L)
                .level(1)
                .sortOrder(1)
                .icon("icon-electronics")
                .status(1)
                .build();
    }

    @Test
    @DisplayName("创建分类 - 成功")
    void createCategory_Success() throws Exception {
        when(categoryService.createCategory(any(CategoryDTO.class))).thenReturn(testCategoryDTO);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCategoryDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("电子产品"));
    }

    @Test
    @DisplayName("创建分类 - 失败")
    void createCategory_Failure() throws Exception {
        when(categoryService.createCategory(any(CategoryDTO.class)))
                .thenThrow(new RuntimeException("分类名称已存在"));

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCategoryDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("根据ID查询分类 - 成功")
    void getCategory_Success() throws Exception {
        when(categoryService.getCategoryById(1L)).thenReturn(testCategoryDTO);

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("电子产品"));
    }

    @Test
    @DisplayName("根据ID查询分类 - 不存在")
    void getCategory_NotFound() throws Exception {
        when(categoryService.getCategoryById(999L))
                .thenThrow(new RuntimeException("分类不存在"));

        mockMvc.perform(get("/categories/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("查询所有分类 - 成功")
    void getAllCategories_Success() throws Exception {
        List<CategoryDTO> categories = Arrays.asList(testCategoryDTO);
        when(categoryService.getAllCategories()).thenReturn(categories);

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("电子产品"));
    }

    @Test
    @DisplayName("查询所有分类 - 空列表")
    void getAllCategories_Empty() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("查询顶级分类 - 成功")
    void getTopCategories_Success() throws Exception {
        List<CategoryDTO> categories = Arrays.asList(testCategoryDTO);
        when(categoryService.getTopCategories()).thenReturn(categories);

        mockMvc.perform(get("/categories/top"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("查询子分类 - 成功")
    void getSubCategories_Success() throws Exception {
        CategoryDTO subCategory = CategoryDTO.builder()
                .id(2L)
                .name("手机")
                .parentId(1L)
                .level(2)
                .status(1)
                .build();
        when(categoryService.getSubCategories(1L)).thenReturn(Arrays.asList(subCategory));

        mockMvc.perform(get("/categories/1/children"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("手机"));
    }

    @Test
    @DisplayName("查询分类树 - 成功")
    void getCategoryTree_Success() throws Exception {
        List<CategoryDTO> tree = Arrays.asList(testCategoryDTO);
        when(categoryService.getCategoryTree(1L)).thenReturn(tree);

        mockMvc.perform(get("/categories/1/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("更新分类 - 成功")
    void updateCategory_Success() throws Exception {
        CategoryDTO updatedDTO = CategoryDTO.builder()
                .id(1L)
                .name("更新后的分类")
                .parentId(0L)
                .level(1)
                .status(1)
                .build();
        when(categoryService.updateCategory(eq(1L), any(CategoryDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("更新后的分类"));
    }

    @Test
    @DisplayName("更新分类 - 失败")
    void updateCategory_Failure() throws Exception {
        when(categoryService.updateCategory(eq(999L), any(CategoryDTO.class)))
                .thenThrow(new RuntimeException("分类不存在"));

        mockMvc.perform(put("/categories/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testCategoryDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("删除分类 - 成功")
    void deleteCategory_Success() throws Exception {
        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("分类删除成功"));
    }

    @Test
    @DisplayName("删除分类 - 失败")
    void deleteCategory_Failure() throws Exception {
        doThrow(new RuntimeException("该分类下有子分类"))
                .when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("删除分类 - 有商品无法删除")
    void deleteCategory_HasProducts() throws Exception {
        doThrow(new RuntimeException("该分类下有商品，无法删除"))
                .when(categoryService).deleteCategory(2L);

        mockMvc.perform(delete("/categories/2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
}
