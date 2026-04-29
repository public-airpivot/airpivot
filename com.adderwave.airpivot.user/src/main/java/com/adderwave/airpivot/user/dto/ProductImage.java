package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class ProductImage {
    private Long imageId;
    private Long productId;
    private String imagePath;
    private Integer sortOrder;
}
