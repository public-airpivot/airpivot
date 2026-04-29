package com.adderwave.airpivot.user.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class PackageReservationLookupDetailResponse {
    private Long reservationId;
    private String reservationCode;

    private Long productId;
    private Long departureId;
    private String memberId;

    private String reserverName;
    private String reserverPhone;
    private String reserverEmail;

    private Integer option1Qty;
    private Integer option2Qty;
    private Integer option3Qty;
    private Integer option4Qty;

    private Integer headcount;
    private Integer totalPrice;

    private String reservationStatus;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime paymentConfirmedAt;
    private String cancelReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<PackageReservationTravelerResponse> travelers;
}