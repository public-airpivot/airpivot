package com.adderwave.airpivot.api.flight.airport;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AirportGroupDto {
	private String regionCode;
	private String regionName;
	private List<AirportOptionDto> airports;
}
