package com.adderwave.airpivot.api.flight.pricing;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/flight-margin-policies")
@RequiredArgsConstructor
public class FlightMarginPolicyController {

    private final FlightPricingReviewService flightPricingReviewService;

    @GetMapping
    public List<FlightMarginPolicyReviewDto> getFlightMarginPolicies(
            @RequestParam(value = "airline", required = false) String airline
    ) {
        return flightPricingReviewService.getPolicies(airline);
    }

    @GetMapping("/{airlineName}")
    public FlightMarginPolicyReviewDto getFlightMarginPolicy(
            @PathVariable("airlineName") String airlineName
    ) {
        return flightPricingReviewService.getPolicy(airlineName);
    }

    @PutMapping("/{airlineName}")
    public FlightMarginPolicyReviewDto updateFlightMarginPolicy(
            @PathVariable("airlineName") String airlineName,
            @RequestBody FlightMarginPolicyReviewDto request
    ) {
        return flightPricingReviewService.updatePolicy(airlineName, request);
    }
}