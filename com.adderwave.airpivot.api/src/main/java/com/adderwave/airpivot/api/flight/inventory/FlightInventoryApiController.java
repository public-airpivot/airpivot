package com.adderwave.airpivot.api.flight.inventory;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/flight-inventories")
@RequiredArgsConstructor
public class FlightInventoryApiController {

    private final FlightInventoryService flightInventoryService;

    @GetMapping
    public List<FlightInventoryAdminRowDto> getInventories(
            @RequestParam("date") String date,
            @RequestParam(value = "departure", required = false) String departure,
            @RequestParam(value = "arrival", required = false) String arrival,
            @RequestParam(value = "airline", required = false) String airline
    ) {
        return flightInventoryService.getInventoryRows(date, departure, arrival, airline);
    }

    @PutMapping("/{flightId}")
    public String saveInventory(
            @PathVariable("flightId") Long flightId,
            @RequestBody FlightInventorySaveRequest request
    ) {
        flightInventoryService.saveInventory(flightId, request);
        return "저장 완료";
    }

    @PostMapping("/initialize")
    public FlightInventoryBulkResultDto bulkInitialize(
            @RequestBody FlightInventoryBulkCreateRequest request
    ) {
        return flightInventoryService.bulkInitialize(request);
    }

    @PutMapping("/bulk")
    public FlightInventoryBulkResultDto bulkUpdate(
            @RequestBody FlightInventoryBulkUpdateRequest request
    ) {
        return flightInventoryService.bulkUpdate(request);
    }
}