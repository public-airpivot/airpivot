package com.adderwave.airpivot.web.controller;

import java.util.List;

import lombok.Data;

@Data
public class AirBookingDetailResponse {
	private String bookingCode;
    private String tripType;
    private String bookingStatus;
    private int totalPrice;
    private int adultCount;
    private int childCount;
    private int infantCount;
    private String holdExpiresAt;

    private String bookerName;
    private String bookerPhone;
    private String bookerEmail;

    private AirBookingSegmentResponse outboundSegment;
    private AirBookingSegmentResponse inboundSegment;

    private List<AirBookingPassengerResponse> passengers;
}
