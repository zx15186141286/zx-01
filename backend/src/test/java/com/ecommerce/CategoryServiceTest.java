package com.ecommerce;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CategoryService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category testCategory;
    private CategoryDTO testCategoryDTO;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .id(1L)
                .name("电子产品")
                .parentId(0L)
                .level(1)
                .sortOrder(1)
                .icon("icon-electronics")
                .status(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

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

    // ========== 创建分类测试 ==========

    @Test
    @DisplayName("创建分类 - 成功")
    void createCategory_Success() {
        when(categoryRepository.existsByNameAndParentId(anyString(), anyLong())).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        CategoryDTO result = categoryService.createCategory(testCategoryDTO);

        assertNotNull(result);
        assertEquals("电子产品", result.getName());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("创建分类 - 名称重复失败")
    void createCategory_DuplicateName_Failure() {
        when(categoryRepository.existsByNameAndParentId(anyString(), anyLong())).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            categoryService.createCategory(testCategoryDTO)
        );

        assertTrue(exception.getMessage().contains("同级分类名称已存在"));
    }

    @Test
    @DisplayName("创建分类 - parentId为null时设为0")
    void createCategory_NullParentId_SetsToZero() {
        CategoryDTO dto = CategoryDTO.builder()
                .name("新分类")
                .parentId(null)
                .build();
        
        when(categoryRepository.existsByNameAndParentId(eq("新分类"), eq(0L))).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        CategoryDTO result = categoryService.createCategory(dto);

        assertNotNull(result);
    }

    // ========== 查询分类测试 ==========

    @Test
    @DisplayName("根据ID查询分类 - 成功")
    void getCategoryById_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        CategoryDTO result = categoryService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("电子产品", result.getName());
    }

    @Test
    @DisplayName("根据ID查询分类 - 不存在")
    void getCategoryById_NotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            categoryService.getCategoryById(999L)
        );

        assertTrue(exception.getMessage().contains("分类不存在"));
    }

    @Test
    @DisplayName("查询所有分类 - 成功")
    void getAllCategories_Success() {
        List<Category> categories = Arrays.asList(testCategory);
        when(categoryRepository.findByStatusOrderBySortOrderAsc(1)).thenReturn(categories);

        List<CategoryDTO> result = categoryService.getAllCategories();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("查询所有分类 - 空列表")
    void getAllCategories_EmptyList() {
        when(categoryRepository.findByStatusOrderBySortOrderAsc(1)).thenReturn(Collections.emptyList());

        List<CategoryDTO> result = categoryService.getAllCategories();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("查询顶级分类 - 成功")
    void getTopCategories_Success() {
        List<Category> categories = Arrays.asList(testCategory);
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(0L, 1)).thenReturn(categories);

        List<CategoryDTO> result = categoryService.getTopCategories();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("查询子分类 - 成功")
    void getSubCategories_Success() {
        Category subCategory = Category.builder()
                .id(2L)
                .name("手机")
                .parentId(1L)
                .level(2)
                .status(1)
                .build();
        when(categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(1L, 1))
                .thenReturn(Arrays.asList(subCategory));

        List<CategoryDTO> result = categoryService.getSubCategories(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("手机", result.get(0).getName());
    }

    @Test
    @DisplayName("查询分类树 - 成功")
    void getCategoryTree_Success() {
        List<Category> tree = Arrays.asList(testCategory);
        when(categoryRepository.findCategoryTree(1L)).thenReturn(tree);

        List<CategoryDTO> result = categoryService.getCategoryTree(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========== 更新分类测试 ==========

    @Test
    @DisplayName("更新分类 - 成功")
    void updateCategory_Success() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        CategoryDTO updateDTO = CategoryDTO.builder()
                .name("更新后的名称")
                .parentId(0L)
                .level(1)
                .sortOrder(2)
                .icon("new-icon")
                .status(1)
                .build();

        CategoryDTO result = categoryService.updateCategory(1L, updateDTO);

        assertNotNull(result);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("更新分类 - 分类不存在")
    void updateCategory_NotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            categoryService.updateCategory(999L, testCategoryDTO)
        );

        assertTrue(exception.getMessage().contains("分类不存在"));
    }

    @Test
    @DisplayName("更新分类 - 部分字段更新")
    void updateCategory_PartialUpdate() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        CategoryDTO partialDTO = CategoryDTO.builder()
                .name("仅更新名称")
                .build();

        CategoryDTO result = categoryService.updateCategory(1L, partialDTO);

        assertNotNull(result);
    }

    // ========== 删除分类测试 ==========

    @Test
    @DisplayName("删除分类 - 成功")
    void deleteCategory_Success() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(categoryRepository.countByParentId(1L)).thenReturn(0L);
        when(productRepository.countByCategoryId(1L)).thenReturn(0L);
        doNothing().when(categoryRepository).deleteById(1L);

        assertDoesNotThrow(() -> categoryService.deleteCategory(1L));
        verify(categoryRepository).deleteById(1L);
    }

    @Test
    @DisplayName("删除分类 - 分类不存在")
    void deleteCategory_NotFound() {
        when(categoryRepository.existsById(999L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            categoryService.deleteCategory(999L)
        );

        assertTrue(exception.getMessage().contains("分类不存在"));
    }

    @Test
    @DisplayName("删除分类 - 有子分类无法删除")
    void deleteCategory_HasChildren() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(categoryRepository.countByParentId(1L)).thenReturn(3L);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            categoryService.deleteCategory(1L)
        );

        assertTrue(exception.getMessage().contains("该分类下有子分类"));
    }

    @Test
    @DisplayName("删除分类 - 有商品无法删除")
    void deleteCategory_HasProducts() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(categoryRepository.countByParentId(1L)).thenReturn(0L);
        when(productRepository.countByCategoryId(1L)).thenReturn(5L);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            categoryService.deleteCategory(1L)
        );

        assertTrue(exception.getMessage().contains("该分类下有商品"));
    }

    // ========== DTO转换测试 ==========

    @Test
    @DisplayName("转换DTO - 有父分类名称")
    void convertToDTO_WithParentName() {
        Category parentCategory = Category.builder()
                .id(1L)
                .name("父分类")
                .build();
        Category childCategory = Category.builder()
                .id(2L)
                .name("子分类")
                .parentId(1L)
                .level(2)
                .status(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(childCategory));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(parentCategory));

        CategoryDTO result = categoryService.getCategoryById(2L);

        assertNotNull(result);
        assertEquals("父分类", result.getParentName());
    }

    @Test
    @DisplayName("转换DTO - 父分类不存在")
    void convertToDTO_ParentNotFound() {
        Category childCategory = Category.builder()
                .id(2L)
                .name("子分类")
                .parentId(999L)
                .level(2)
                .status(1)
                .build();

        when(categoryRepository.findById(2L)).thenReturn(Optional.of(childCategory));
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        CategoryDTO result = categoryService.getCategoryById(2L);

        assertNotNull(result);
        assertEquals("", result.getParentName());
    }

    @Test
    @DisplayName("转换DTO - 顶级分类无父分类")
    void convertToDTO_TopLevelCategory() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        CategoryDTO result = categoryService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals("", result.getParentName());
    }

    @Test
    @DisplayName("转换DTO - 时间字段为null")
    void convertToDTO_NullTimestamps() {
        Category categoryNoTime = Category.builder()
                .id(3L)
                .name("无时间分类")
                .parentId(0L)
                .level(1)
                .status(1)
                .createdAt(null)
                .updatedAt(null)
                .build();

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(categoryNoTime));

        CategoryDTO result = categoryService.getCategoryById(3L);

        assertNotNull(result);
        assertNull(result.getCreatedAt());
        assertNull(result.getUpdatedAt());
    }
}
