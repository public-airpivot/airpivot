package com.adderwave.airpivot.api.flight.booking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/air-booking-jobs")
@RequiredArgsConstructor
public class AirBookingJobController {

    private final AirBookingExpiryService airBookingExpiryService;

    @GetMapping("/expire-helds")
    public AirBookingExpireJobResult expireHelds(
            @RequestParam(value = "batchSize", defaultValue = "100") int batchSize
    ) {
        return airBookingExpiryService.expireExpiredHeldBookings(batchSize);
    }
}