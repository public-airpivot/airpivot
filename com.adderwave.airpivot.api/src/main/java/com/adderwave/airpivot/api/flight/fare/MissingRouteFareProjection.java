package com.adderwave.airpivot.api.flight.fare;

public interface MissingRouteFareProjection {
	String getDepAirportCode();
	String getArrAirportCode();
	String getRawAirlineName();
	Integer getAvgDurationMinutes();
}
