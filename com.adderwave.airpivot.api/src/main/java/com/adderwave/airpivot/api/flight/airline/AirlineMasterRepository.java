package com.adderwave.airpivot.api.flight.airline;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AirlineMasterRepository extends JpaRepository<AirlineMaster, String>{
	Optional<AirlineMaster> findByAirlineName(String airlineName);

}
