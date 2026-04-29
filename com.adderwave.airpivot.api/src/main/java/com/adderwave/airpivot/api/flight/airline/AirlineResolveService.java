package com.adderwave.airpivot.api.flight.airline;

import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirlineResolveService {

	private final AirlineAliasRepository aliasRepository;
	private final AirlineMasterRepository masterRepository;
	
	public Optional<AirlineMaster> resolve(String rawAirlineName){
		if(rawAirlineName == null || rawAirlineName.isBlank()) {
			return Optional.empty();
		}
		
		String normalized = rawAirlineName.trim();
		
		Optional<AirlineAlias> alias = aliasRepository.findByAliasName(normalized);
		if(alias.isPresent()) {
			return Optional.of(alias.get().getAirlineMaster());
		}
	
		return masterRepository.findByAirlineName(normalized);
	}
}
