package com.adderwave.airpivot.api.flight.booking;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AirBookingReserveInfoRequest {

	private String bookerName;
	private String bookerPhone;
	private String bookerEmail;
	private List<AirPassengerRequest> passengers;
}
