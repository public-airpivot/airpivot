package com.adderwave.airpivot.user.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PackageReservationMyListResponse {
    private Long reservationId;
    private String reservationCode;
    private String reserverName;
    private Integer headcount;
    private Integer totalPrice;
    private String reservationStatus;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime createdAt;
}