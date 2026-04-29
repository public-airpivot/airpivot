package com.adderwave.airpivot.api.flight.booking;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AirBookingHoldRequest {
	private String memberId;
	private String tripType;         // ONE_WAY / ROUND_TRIP
    private Long outboundFlightId;
    private Long inboundFlightId;
    private int adultCount;
    private int childCount;
    private int infantCount;
}
