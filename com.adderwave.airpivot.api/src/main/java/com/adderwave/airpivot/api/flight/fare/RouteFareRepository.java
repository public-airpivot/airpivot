package com.adderwave.airpivot.api.flight.fare;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteFareRepository extends JpaRepository<RouteFare, RouteFareId>{

	Optional<RouteFare> findByDepAirportAndArrAirportAndAirlineName(String dep, String arr, String airline);
	
	List<RouteFare> findAllByOrderByDepAirportAscArrAirportAscAirlineNameAsc();
}
