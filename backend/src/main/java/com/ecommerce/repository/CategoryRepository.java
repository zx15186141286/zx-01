package com.ecommerce.repository;

import com.ecommerce.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品分类数据访问层
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 根据父分类ID查询子分类
     */
    List<Category> findByParentIdAndStatusOrderBySortOrderAsc(Long parentId, Integer status);

    /**
     * 根据层级查询分类
     */
    List<Category> findByLevelAndStatusOrderBySortOrderAsc(Integer level, Integer status);

    /**
     * 查询所有启用的分类
     */
    List<Category> findByStatusOrderBySortOrderAsc(Integer status);

    /**
     * 根据名称查询分类
     */
    List<Category> findByNameContaining(String name);

    /**
     * 检查分类名称是否存在（同级）
     */
    boolean existsByNameAndParentId(String name, Long parentId);

    /**
     * 查询分类及其子分类
     */
    @Query("SELECT c FROM Category c WHERE c.id = :id OR c.parentId = :id ORDER BY c.level, c.sortOrder")
    List<Category> findCategoryTree(@Param("id") Long id);

    /**
     * 统计子分类数量
     */
    long countByParentId(Long parentId);
}
