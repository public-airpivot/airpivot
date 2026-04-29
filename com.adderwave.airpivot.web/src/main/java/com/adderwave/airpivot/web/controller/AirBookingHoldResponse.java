package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class AirBookingHoldResponse {
	private String bookingCode;
	private String bookingStatus;
	private int totalPrice;
	private String holdExpiresAt;
}
