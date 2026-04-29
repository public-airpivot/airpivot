package com.adderwave.airpivot.api.flight.booking;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AirBookingExpiryScheduler {

    private final AirBookingExpiryService airBookingExpiryService;

    @Value("${air.booking.hold-expire.batch-size:100}")
    private int batchSize;

    @Scheduled(
            fixedDelayString = "${air.booking.hold-expire.fixed-delay-ms:60000}",
            initialDelayString = "${air.booking.hold-expire.initial-delay-ms:15000}"
    )
    public void expireHeldBookings() {
        AirBookingExpireJobResult result = airBookingExpiryService.expireExpiredHeldBookings(batchSize);

        if (result.getTargetCount() > 0) {
            System.out.println(
                    "[AIR-BOOKING-EXPIRE] target=" + result.getTargetCount()
                    + ", success=" + result.getSuccessCount()
                    + ", fail=" + result.getFailCount()
            );
        }
    }
}