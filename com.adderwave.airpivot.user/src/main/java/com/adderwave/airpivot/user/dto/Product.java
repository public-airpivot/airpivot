package com.adderwave.airpivot.user.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long productId;
    private Long categoryId;
    private String categoryName;
    private String categoryCode;
    private Long regionId;
    private String regionName;
    private String status;
    private String visible;
    private String closeReason;
    private String closeMemo;
    private String name;
    private String subtitle;
    private String keywords;
    private String departureConfirmed;
    private String departureDays;
    private LocalDate saleStartDate;
    private LocalDate saleEndDate;
    private String summary;
    private String thumbnail;
    private String description;
    // 예약옵션
    private String option1Name;
    private String option1Desc;
    private Long option1RegularPrice;
    private Long option1SalePrice;
    private String option2Name;
    private String option2Desc;
    private Long option2RegularPrice;
    private Long option2SalePrice;
    private String option3Name;
    private String option3Desc;
    private Long option3RegularPrice;
    private Long option3SalePrice;
    private String option4Name;
    private String option4Desc;
    private Long option4RegularPrice;
    private Long option4SalePrice;
    // 포함/불포함
    private String include1;
    private String include2;
    private String include3;
    private String include4;
    private String include5;
    private String exclude1;
    private String exclude2;
    private String exclude3;
    // 선택사항·이용안내
    private String optionalInfo;
    private String guide1;
    private String guide2;
    private String guide3;
    private String guide4;
    private String pdfFile;
    // 일정표
    private String scheduleUse;
    private String scheduleContent;
    // 선택관광
    private String optionalTourUse;
    private String optionalTourContent;
    // 참고사항
    private String noteTitle1;
    private String noteDesc1;
    private String noteTitle2;
    private String noteDesc2;
    private String noteTitle3;
    private String noteDesc3;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private String lastModifiedFields;
    private Integer departureCount;
    private Integer displayCount;
    private Integer recOrder;
    // 카테고리 예약 규칙 (JOIN)
    private Integer defaultAdultQty;
    private String lockAdultQtyYn;
    private String useChildYn;
    private String useInfantYn;
    private String useDisabledYn;
    private String bookingNotice;
}
