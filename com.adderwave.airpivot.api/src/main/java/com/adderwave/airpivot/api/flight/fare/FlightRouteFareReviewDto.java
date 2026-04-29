package com.adderwave.airpivot.api.flight.fare;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FlightRouteFareReviewDto {

	private String departure;
	private String arrival;
	private String airline;
	private int baseFare;
	private boolean policyExists;
}
