package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class AirBookingAdminListRowDto {
    private String bookingCode;
    private String memberId;
    private String tripType;
    private String bookingStatus;

    private String depAirportCode;
    private String arrAirportCode;
    private String departTime;
    private String returnTime;

    private int adultCount;
    private int childCount;
    private int infantCount;

    private int totalPrice;
    private String holdExpiresAt;
    private String createdAt;
}