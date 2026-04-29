package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class AirBookingPassengerResponse {

	private String passengerType;
	private String lastName;
	private String firstName;
	private String birthDate;
	private String gender;
}
