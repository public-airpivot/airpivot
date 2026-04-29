package com.adderwave.airpivot.api.flight.booking;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AirBookingSegmentRepository extends JpaRepository<AirBookingSegment, Long>{

	List<AirBookingSegment> findByBookingIdOrderBySegmentIdAsc(Long bookingId);
}
