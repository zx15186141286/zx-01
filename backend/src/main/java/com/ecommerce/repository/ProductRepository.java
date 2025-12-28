package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 商品数据访问层
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 根据SKU查询商品
     */
    Optional<Product> findBySku(String sku);

    /**
     * 检查SKU是否存在
     */
    boolean existsBySku(String sku);

    /**
     * 根据分类ID查询商品列表
     */
    List<Product> findByCategoryIdAndStatus(Long categoryId, Integer status);

    /**
     * 根据品牌查询商品
     */
    List<Product> findByBrandAndStatus(String brand, Integer status);

    /**
     * 分页查询上架商品
     */
    Page<Product> findByStatus(Integer status, Pageable pageable);

    /**
     * 根据分类ID分页查询商品
     */
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);
    
    /**
     * 根据多个分类ID分页查询商品
     */
    Page<Product> findByCategoryIdIn(List<Long> categoryIds, Pageable pageable);

    /**
     * 查询热门商品
     */
    List<Product> findByIsHotAndStatusOrderBySalesDesc(Integer isHot, Integer status);

    /**
     * 查询新品
     */
    List<Product> findByIsNewAndStatusOrderByCreatedAtDesc(Integer isNew, Integer status);

    /**
     * 查询推荐商品
     */
    List<Product> findByIsRecommendAndStatus(Integer isRecommend, Integer status);

    /**
     * 商品名称模糊查询
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword%")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 价格区间查询
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.status = 1")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                    @Param("maxPrice") BigDecimal maxPrice, 
                                    Pageable pageable);

    /**
     * 统计分类下商品数量
     */
    long countByCategoryId(Long categoryId);

    /**
     * 批量更新商品状态
     */
    @Query("UPDATE Product p SET p.status = :status WHERE p.id IN :ids")
    int updateStatusByIds(@Param("ids") List<Long> ids, @Param("status") Integer status);
}
