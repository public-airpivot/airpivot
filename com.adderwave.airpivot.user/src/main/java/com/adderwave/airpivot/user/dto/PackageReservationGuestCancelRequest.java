package com.adderwave.airpivot.user.dto;

import lombok.Data;

@Data
public class PackageReservationGuestCancelRequest {
    private String reservationCode;
    private String phone;
}