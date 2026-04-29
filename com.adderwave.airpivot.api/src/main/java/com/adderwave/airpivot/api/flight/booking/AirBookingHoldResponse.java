package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingHoldResponse {
	private String bookingCode;
	private String bookingStatus;
	private int totalPrice;
	private LocalDateTime holdExpiresAt;
}
