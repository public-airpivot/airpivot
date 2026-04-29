package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class AirBookingSegmentResponse {
	private String direction;
    private String airline;
    private String flightNo;
    private String depAirportCode;
    private String arrAirportCode;
    private String depTime;
    private String arrTime;
    private int durationMinutes;
    private int totalPrice;
}
