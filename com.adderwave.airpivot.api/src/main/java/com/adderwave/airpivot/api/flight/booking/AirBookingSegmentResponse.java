package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingSegmentResponse {
	private String direction;
	private String airline;
	private String flightNo;
	private String depAirportCode;
    private String arrAirportCode;
    private LocalDateTime depTime;
    private LocalDateTime arrTime;
    private int durationMinutes;
    private int totalPrice;
}
