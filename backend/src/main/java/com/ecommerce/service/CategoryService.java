package com.ecommerce.service;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务层
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 创建分类
     */
    @Transactional
    public CategoryDTO createCategory(CategoryDTO dto) {
        log.info("Creating category: {}", dto.getName());

        // 检查同级是否存在相同名称
        Long parentId = dto.getParentId() != null ? dto.getParentId() : 0L;
        if (categoryRepository.existsByNameAndParentId(dto.getName(), parentId)) {
            throw new RuntimeException("同级分类名称已存在: " + dto.getName());
        }

        Category category = convertToEntity(dto);
        category = categoryRepository.save(category);

        log.info("Category created with id: {}", category.getId());
        return convertToDTO(category);
    }

    /**
     * 根据ID查询分类
     */
    @Transactional(readOnly = true)
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在: " + id));
        return convertToDTO(category);
    }

    /**
     * 更新分类
     */
    @Transactional
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) {
        log.info("Updating category: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在: " + id));

        updateEntityFromDTO(category, dto);
        category = categoryRepository.save(category);

        log.info("Category updated: {}", id);
        return convertToDTO(category);
    }

    /**
     * 删除分类
     */
    @Transactional
    public void deleteCategory(Long id) {
        log.info("Deleting category: {}", id);

        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("分类不存在: " + id);
        }

        // 检查是否有子分类
        if (categoryRepository.countByParentId(id) > 0) {
            throw new RuntimeException("该分类下有子分类，无法删除");
        }

        // 检查是否有商品
        if (productRepository.countByCategoryId(id) > 0) {
            throw new RuntimeException("该分类下有商品，无法删除");
        }

        categoryRepository.deleteById(id);
        log.info("Category deleted: {}", id);
    }

    /**
     * 查询所有分类
     */
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findByStatusOrderBySortOrderAsc(1)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查询顶级分类
     */
    @Transactional(readOnly = true)
    public List<CategoryDTO> getTopCategories() {
        return categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(0L, 1)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查询子分类
     */
    @Transactional(readOnly = true)
    public List<CategoryDTO> getSubCategories(Long parentId) {
        return categoryRepository.findByParentIdAndStatusOrderBySortOrderAsc(parentId, 1)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 查询分类树
     */
    @Transactional(readOnly = true)
    public List<CategoryDTO> getCategoryTree(Long id) {
        return categoryRepository.findCategoryTree(id)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ===== 转换方法 =====

    private Category convertToEntity(CategoryDTO dto) {
        return Category.builder()
                .name(dto.getName())
                .parentId(dto.getParentId() != null ? dto.getParentId() : 0L)
                .level(dto.getLevel() != null ? dto.getLevel() : 1)
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .icon(dto.getIcon())
                .status(dto.getStatus() != null ? dto.getStatus() : 1)
                .build();
    }

    private void updateEntityFromDTO(Category category, CategoryDTO dto) {
        category.setName(dto.getName());
        if (dto.getParentId() != null) category.setParentId(dto.getParentId());
        if (dto.getLevel() != null) category.setLevel(dto.getLevel());
        if (dto.getSortOrder() != null) category.setSortOrder(dto.getSortOrder());
        category.setIcon(dto.getIcon());
        if (dto.getStatus() != null) category.setStatus(dto.getStatus());
    }

    private CategoryDTO convertToDTO(Category category) {
        String parentName = "";
        if (category.getParentId() != null && category.getParentId() > 0) {
            parentName = categoryRepository.findById(category.getParentId())
                    .map(Category::getName)
                    .orElse("");
        }

        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .parentId(category.getParentId())
                .parentName(parentName)
                .level(category.getLevel())
                .sortOrder(category.getSortOrder())
                .icon(category.getIcon())
                .status(category.getStatus())
                .createdAt(category.getCreatedAt() != null ? category.getCreatedAt().format(FORMATTER) : null)
                .updatedAt(category.getUpdatedAt() != null ? category.getUpdatedAt().format(FORMATTER) : null)
                .build();
    }
}
