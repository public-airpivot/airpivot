package com.adderwave.airpivot.user.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PackageReservationLookupListResponse {
    private String reservationCode;
    private String reservationStatus;
    private Integer headcount;
    private Integer totalPrice;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime createdAt;
}