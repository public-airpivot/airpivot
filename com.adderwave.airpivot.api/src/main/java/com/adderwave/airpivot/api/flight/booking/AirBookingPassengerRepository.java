package com.adderwave.airpivot.api.flight.booking;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AirBookingPassengerRepository extends JpaRepository<AirBookingPassenger, Long>{

	List<AirBookingPassenger> findByBookingIdOrderByPassengerIdAsc(Long bookingId);
	
	void deleteByBookingId(Long bookingId);
}
