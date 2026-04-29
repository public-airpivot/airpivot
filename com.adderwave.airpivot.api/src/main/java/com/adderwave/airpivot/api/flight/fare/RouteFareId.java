package com.adderwave.airpivot.api.flight.fare;

import java.io.Serializable;

import lombok.Data;

@Data
public class RouteFareId implements Serializable{
	private String depAirport;
	private String arrAirport;
	private String airlineName;
}
