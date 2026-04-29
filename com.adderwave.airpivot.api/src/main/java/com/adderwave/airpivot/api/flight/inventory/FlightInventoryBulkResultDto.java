package com.adderwave.airpivot.api.flight.inventory;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FlightInventoryBulkResultDto {
    private int targetCount;
    private int createdCount;
    private int updatedCount;
    private String message;
}