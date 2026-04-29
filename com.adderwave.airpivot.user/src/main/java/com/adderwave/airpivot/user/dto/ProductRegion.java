package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class ProductRegion {
    private Long regionId;
    private String regionCode;
    private String regionName;
    private Integer displayOrder;
    private Integer productCount;
}
