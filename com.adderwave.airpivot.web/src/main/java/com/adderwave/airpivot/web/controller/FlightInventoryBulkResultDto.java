package com.adderwave.airpivot.web.controller;

import lombok.Data;

@Data
public class FlightInventoryBulkResultDto {
    private int targetCount;
    private int createdCount;
    private int updatedCount;
    private String message;
}