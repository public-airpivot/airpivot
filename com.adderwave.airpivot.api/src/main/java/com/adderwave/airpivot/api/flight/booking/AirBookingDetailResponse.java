package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingDetailResponse {
    private String bookingCode;
    private String tripType;
    private String bookingStatus;
    private int totalPrice;
    private int adultCount;
    private int childCount;
    private int infantCount;
    private LocalDateTime holdExpiresAt;

    private String bookerName;
    private String bookerPhone;
    private String bookerEmail;

    private AirBookingSegmentResponse outboundSegment;
    private AirBookingSegmentResponse inboundSegment;

    private List<AirBookingPassengerResponse> passengers;
}