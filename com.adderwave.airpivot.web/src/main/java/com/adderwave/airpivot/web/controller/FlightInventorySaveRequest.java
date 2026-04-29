package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightInventorySaveRequest {
    private int totalSeats;
    private String stopSale;
}