package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightInventoryBulkCreateRequest {
    private String date;
    private String departure;
    private String arrival;
    private String airline;
}