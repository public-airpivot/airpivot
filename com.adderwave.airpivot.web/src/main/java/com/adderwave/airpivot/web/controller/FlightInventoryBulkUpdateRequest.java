package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightInventoryBulkUpdateRequest {
    private String date;
    private String departure;
    private String arrival;
    private String airline;

    private Integer totalSeats;
    private String stopSale;
}