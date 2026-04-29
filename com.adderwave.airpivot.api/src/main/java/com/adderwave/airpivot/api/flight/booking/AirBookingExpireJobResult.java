package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class AirBookingExpireJobResult {
	private LocalDateTime requestedAt;
    private int targetCount;
    private int successCount;
    private int failCount;
    private List<String> failedBookingCodes;
    private String message;
    
    public AirBookingExpireJobResult(
            LocalDateTime requestedAt,
            int targetCount,
            int successCount,
            int failCount,
            List<String> failedBookingCodes,
            String message
    ) {
        this.requestedAt = requestedAt;
        this.targetCount = targetCount;
        this.successCount = successCount;
        this.failCount = failCount;
        this.failedBookingCodes = failedBookingCodes;
        this.message = message;
    }
}
