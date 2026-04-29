package com.adderwave.airpivot.api.flight.inventory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

@Repository
public interface FlightInventoryRepository extends JpaRepository<FlightInventory, Long> {

    @Query("select fi.flightId from FlightInventory fi where fi.flightId in :flightIds")
    List<Long> findExistingFlightIds(@Param("flightIds") List<Long> flightIds);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select fi from FlightInventory fi where fi.flightId = :flightId")
    Optional<FlightInventory> findByFlightIdForUpdate(@Param("flightId") Long flightId);
}