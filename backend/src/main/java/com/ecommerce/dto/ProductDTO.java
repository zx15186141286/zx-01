package com.ecommerce.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 商品DTO - 用于API请求和响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    private Long id;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "商品名称不能超过200个字符")
    private String name;

    @Size(max = 500, message = "副标题不能超过500个字符")
    private String subtitle;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    private String categoryName;

    @Size(max = 100, message = "品牌名称不能超过100个字符")
    private String brand;

    @NotBlank(message = "SKU编码不能为空")
    @Size(max = 50, message = "SKU编码不能超过50个字符")
    private String sku;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    @DecimalMin(value = "0.01", message = "原价必须大于0")
    private BigDecimal originalPrice;

    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    private Integer sales;

    private String mainImage;

    private String subImages;

    private String description;

    private String specifications;

    @Min(value = 0, message = "状态值无效")
    @Max(value = 2, message = "状态值无效")
    private Integer status;

    private Integer isHot;

    private Integer isNew;

    private Integer isRecommend;

    private String createdAt;

    private String updatedAt;
}
