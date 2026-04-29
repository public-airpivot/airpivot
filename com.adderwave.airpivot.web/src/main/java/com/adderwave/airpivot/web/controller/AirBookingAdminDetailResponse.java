package com.adderwave.airpivot.web.controller;

import java.util.List;

import lombok.Data;

@Data
public class AirBookingAdminDetailResponse {
    private String bookingCode;
    private String memberId;
    private String tripType;
    private String bookingStatus;

    private int adultCount;
    private int childCount;
    private int infantCount;
    private int totalPrice;

    private String holdExpiresAt;
    private String bookerName;
    private String bookerPhone;
    private String bookerEmail;

    private String createdAt;
    private String updatedAt;

    private AirBookingSegmentResponse outboundSegment;
    private AirBookingSegmentResponse inboundSegment;
    private List<AirBookingPassengerResponse> passengers;
}