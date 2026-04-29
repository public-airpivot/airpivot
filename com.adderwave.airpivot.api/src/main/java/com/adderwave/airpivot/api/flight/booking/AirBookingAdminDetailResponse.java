package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingAdminDetailResponse {
    private String bookingCode;
    private String memberId;
    private String tripType;
    private String bookingStatus;

    private int adultCount;
    private int childCount;
    private int infantCount;
    private int totalPrice;

    private LocalDateTime holdExpiresAt;
    private String bookerName;
    private String bookerPhone;
    private String bookerEmail;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private AirBookingSegmentResponse outboundSegment;
    private AirBookingSegmentResponse inboundSegment;
    private List<AirBookingPassengerResponse> passengers;
}