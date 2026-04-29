package com.adderwave.airpivot.api.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hotel_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hotelId;

    @Column(unique = true, nullable = false)
    private Integer hotelCode;

    @Column(length = 300)
    private String nameEn;

    @Column(length = 300)
    private String nameKo;

    @Column(length = 10)
    private String countryCode;

    @Column(length = 10)
    private String destinationCode;

    @Column(length = 100)
    private String destinationName;

    @Column(length = 100)
    private String zoneName;

    private Integer starRating;

    @Column(columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean hasBreakfast = false;

    @Column(precision = 20, scale = 14)
    private BigDecimal latitude;

    @Column(precision = 20, scale = 14)
    private BigDecimal longitude;

    @Column(length = 500)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String descriptionKo;

    @Column(columnDefinition = "TEXT")
    private String notesKo;

    @Column(length = 500)
    private String thumbnail;

    @Column(length = 10)
    private String accommodationType;

    @Column(length = 20)
    private String accommodationTag;

    private Integer ranking;

    @Column(length = 10)
    private String s2cRating;

    @Column(length = 50)
    private String chainCode;

    @Column(length = 200)
    private String chainName;

    @Column(length = 200)
    private String email;

    @Column(length = 500)
    private String web;

    @Column(length = 50)
    private String phone;

    @Column(length = 20)
    private String postalCode;

    @Column(length = 100)
    private String city;

    @Column(length = 500)
    private String segmentsCsv;

    @Column(precision = 12, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal costPrice;

    @Column(precision = 5, scale = 2)
    private BigDecimal profitRate;

    @Column(precision = 12, scale = 2)
    private BigDecimal salePrice;

    @Column(columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean isActive = false;

    private LocalDateTime costUpdatedAt;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = false;
        if (hasBreakfast == null) hasBreakfast = false;
        if (price == null) price = BigDecimal.ZERO;
        if (profitRate == null) profitRate = BigDecimal.ZERO;
        if (salePrice == null) salePrice = BigDecimal.ZERO;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
