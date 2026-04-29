package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class AirBookingHoldRequest {

	private String memberId;
	private String tripType;
	private Long outboundFlightId;
    private Long inboundFlightId;
    private int adultCount;
    private int childCount;
    private int infantCount;
}
