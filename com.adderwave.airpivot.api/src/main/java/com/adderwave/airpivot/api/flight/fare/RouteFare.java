package com.adderwave.airpivot.api.flight.fare;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "air_route_fare")
@Getter
@Setter
@IdClass(RouteFareId.class)
public class RouteFare {

	@Id
	private String depAirport;
	@Id
	private String arrAirport;
	@Id
	private String airlineName;
	private int baseFare;
}
