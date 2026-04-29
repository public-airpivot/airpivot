package com.adderwave.airpivot.user.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductDisplay {
    private Long displayId;
    private String displayType;
    private Long categoryId;
    private Long productId;
    private Integer displayOrder;
    private LocalDateTime createdAt;
    // JOIN으로 가져올 상품 정보
    private String productName;
    private String productSubtitle;
    private String productThumbnail;
    private String productStatus;
    private String productVisible;
    private String categoryName;
}
