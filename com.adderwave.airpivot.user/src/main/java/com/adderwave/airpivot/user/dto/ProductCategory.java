package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class ProductCategory {
    private Long categoryId;
    private String categoryCode;
    private String categoryName;
    private int displayOrder;
    private Integer productCount;
    // 예약 규칙
    private Integer defaultAdultQty;
    private String lockAdultQtyYn;
    private String useChildYn;
    private String useInfantYn;
    private String useDisabledYn;
    private String bookingNotice;
}
