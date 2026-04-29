package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AirBookingPassengerResponse {

	private String passengerType;
	private String lastName;
	private String firstName;
    private LocalDate birthDate;
    private String gender;
}
