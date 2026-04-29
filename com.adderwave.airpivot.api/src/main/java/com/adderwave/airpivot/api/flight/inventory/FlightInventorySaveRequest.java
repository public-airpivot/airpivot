package com.adderwave.airpivot.api.flight.inventory;

import lombok.Data;

@Data
public class FlightInventorySaveRequest {
    private int totalSeats;
    private String stopSale;
}
