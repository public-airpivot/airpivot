package com.adderwave.airpivot.api.flight.schedule;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.api.flight.pricing.PricingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/flights")
@RequiredArgsConstructor
public class FlightSearchApiController {
	
	private final FlightRepository flightRepo;
	private final PricingService pricingService;
	
	@GetMapping
	public List<FlightResponseDto> searchFlights(
			@RequestParam("date") String date, 
			@RequestParam("departure") String departure, 
			@RequestParam("arrival") String arrival) {
		
		List<Flight> schedules = flightRepo.findByFlightDateAndDepAirportCodeAndArrAirportCodeAndIsSellableTrueOrderByDeptimeAsc(
				LocalDate.parse(date), departure, arrival);
		return pricingService.calculateFares(schedules);
	}
}
