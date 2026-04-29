package com.adderwave.airpivot.api.flight.inventory;

import lombok.Data;

@Data
public class FlightInventoryBulkCreateRequest {
    private String date;
    private String departure;
    private String arrival;
    private String airline;
}