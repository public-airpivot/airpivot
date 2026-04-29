package com.adderwave.airpivot.user.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PackageReservationTraveler {
    private Long travelerId;
    private Long reservationId;
    private String travelerType;
    private String lastNameKo;
    private String firstNameKo;
    private String lastNameEn;
    private String firstNameEn;
    private String birthDate;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}