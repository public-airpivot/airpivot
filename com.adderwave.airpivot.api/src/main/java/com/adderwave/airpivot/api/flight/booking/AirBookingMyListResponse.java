package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingMyListResponse {

    private String bookingCode;
    private String tripType;
    private String bookingStatus;

    private String depAirportCode;
    private String arrAirportCode;
    private LocalDateTime departTime;
    private LocalDateTime returnTime;

    private int adultCount;
    private int childCount;
    private int infantCount;

    private int totalPrice;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime createdAt;
}