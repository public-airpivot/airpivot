package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AirPassengerRequest {
	private String passengerType;
	private String lastName;
	private String firstName;
	private LocalDate birthDate;
	private String gender;
}
