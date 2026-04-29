package com.adderwave.airpivot.api.flight.fare;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.adderwave.airpivot.api.flight.schedule.Flight;

public interface FlightPricingBatchRepository extends Repository<Flight, Long>{

	@Query(value = """
	        SELECT
	            fs.dep_airport_code AS depAirportCode,
	            fs.arr_airport_code AS arrAirportCode,
	            fs.airline          AS rawAirlineName,
	            ROUND(AVG(TIMESTAMPDIFF(MINUTE, fs.dep_time, fs.arr_time))) AS avgDurationMinutes
	        FROM flight_schedule fs
	        GROUP BY fs.dep_airport_code, fs.arr_airport_code, fs.airline
	        """, nativeQuery = true)
	    List<MissingRouteFareProjection> findDistinctRouteAirlineWithAvgDuration();
}
