package com.adderwave.airpivot.api.flight.inventory;

import lombok.Data;

@Data
public class FlightInventoryBulkUpdateRequest {
    private String date;
    private String departure;
    private String arrival;
    private String airline;

    private Integer totalSeats; // null 허용
    private String stopSale;    // null/blank 허용
}