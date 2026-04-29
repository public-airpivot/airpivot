package com.adderwave.airpivot.user.controller;

import lombok.Data;

@Data
public class PackageReservationAdminActionRequest {
	private String reservationStatus;
    private String cancelReason;
}
