package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类
 * 对应数据库中的product表
 */
@Entity
@Table(name = "product")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 500)
    private String subtitle;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(length = 100)
    private String brand;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer stock;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer sales;

    @Column(name = "main_image", length = 500)
    private String mainImage;

    @Column(name = "sub_images", columnDefinition = "TEXT")
    private String subImages;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String specifications;

    @Column(columnDefinition = "TINYINT DEFAULT 1")
    private Integer status;

    @Column(name = "is_hot", columnDefinition = "TINYINT DEFAULT 0")
    private Integer isHot;

    @Column(name = "is_new", columnDefinition = "TINYINT DEFAULT 0")
    private Integer isNew;

    @Column(name = "is_recommend", columnDefinition = "TINYINT DEFAULT 0")
    private Integer isRecommend;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
