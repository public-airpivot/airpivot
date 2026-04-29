package com.adderwave.airpivot.api.flight.airline;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AirlineAliasRepository extends JpaRepository<AirlineAlias, Long>{
	Optional<AirlineAlias> findByAliasName(String aliasName);
}
