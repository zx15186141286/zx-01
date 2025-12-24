package com.ecommerce.dto;

import lombok.*;
import jakarta.validation.constraints.*;

/**
 * 分类DTO - 用于API请求和响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDTO {

    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称不能超过100个字符")
    private String name;

    private Long parentId;

    private String parentName;

    @Min(value = 1, message = "层级必须在1-3之间")
    @Max(value = 3, message = "层级必须在1-3之间")
    private Integer level;

    private Integer sortOrder;

    private String icon;

    @Min(value = 0, message = "状态值无效")
    @Max(value = 1, message = "状态值无效")
    private Integer status;

    private String createdAt;

    private String updatedAt;
}
