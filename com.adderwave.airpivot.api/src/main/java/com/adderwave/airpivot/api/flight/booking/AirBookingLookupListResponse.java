package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingLookupListResponse {
    private String bookingCode;
    private String tripType;
    private String bookingStatus;
    private int totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime holdExpiresAt;
}