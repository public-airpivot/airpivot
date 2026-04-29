package com.adderwave.airpivot.api.flight.route;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RouteMasterRepository extends JpaRepository<RouteMaster, Long>{
	Optional<RouteMaster> findByDepAirportAndArrAirport(String depAirport, String arrAirport);
}
