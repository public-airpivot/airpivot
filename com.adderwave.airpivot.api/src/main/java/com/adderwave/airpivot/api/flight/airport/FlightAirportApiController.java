package com.adderwave.airpivot.api.flight.airport;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/flight-airports")
@RequiredArgsConstructor
public class FlightAirportApiController {
	private final FlightAirportService flightAirportService;
	
	@GetMapping("/departures")
	public List<AirportOptionDto> getDepartureAirports(){
		return flightAirportService.getDepartureAirports();
	}
	
	@GetMapping("/arrivals")
	public List<AirportOptionDto> getArrivalAirports(@RequestParam("dep") String dep){
		return flightAirportService.getArrivalAirports(dep);
	}
	
	
	 @GetMapping("/departures/grouped")
	 public List<AirportGroupDto> getGroupedDepartureAirports() {
	    return flightAirportService.getGroupedDepartureAirports();
	 }

	 @GetMapping("/arrivals/grouped")
	 public List<AirportGroupDto> getGroupedArrivalAirports(@RequestParam("dep") String dep) {
	    return flightAirportService.getGroupedArrivalAirports(dep);
	 }
}
