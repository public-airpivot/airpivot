package com.adderwave.airpivot.api.flight.fare;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.api.flight.pricing.FlightPricingReviewService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/flight-route-fares")
@RequiredArgsConstructor
public class FlightRouteFareController {

    private final FlightPricingReviewService flightPricingReviewService;

    @GetMapping
    public List<FlightRouteFareReviewDto> getFlightRouteFares(
            @RequestParam(value = "departure", required = false) String departure,
            @RequestParam(value = "arrival", required = false) String arrival,
            @RequestParam(value = "airline", required = false) String airline,
            @RequestParam(value = "policyMissingOnly", required = false) Boolean policyMissingOnly
    ) {
        return flightPricingReviewService.getRouteFares(departure, arrival, airline, policyMissingOnly);
    }

    @PutMapping
    public FlightRouteFareReviewDto updateFlightRouteFare(
            @RequestParam("departure") String departure,
            @RequestParam("arrival") String arrival,
            @RequestParam("airline") String airline,
            @RequestBody FlightRouteFareUpdateRequest request
    ) {
        return flightPricingReviewService.updateRouteFare(departure, arrival, airline, request);
    }
}