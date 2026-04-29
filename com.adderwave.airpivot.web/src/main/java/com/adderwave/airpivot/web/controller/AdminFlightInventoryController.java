package com.adderwave.airpivot.web.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

@Controller
@RequestMapping("/admin/flight/inventory")
public class AdminFlightInventoryController {

    private final WebClient webClient = WebClient.create("http://localhost:14580");

    @GetMapping
    public String inventoryPage(Model m) {
    	m.addAttribute("pageTitle", "항공재고관리");
    	
        return "admin/flight_inventory";
    }

    @ResponseBody
    @GetMapping("/list")
    public ResponseEntity<List<FlightInventoryAdminRowDto>> getInventoryList(
            @RequestParam("date") String date,
            @RequestParam(value = "departure", required = false) String departure,
            @RequestParam(value = "arrival", required = false) String arrival,
            @RequestParam(value = "airline", required = false) String airline
    ) {
        List<FlightInventoryAdminRowDto> result = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/flight-inventories")
                        .queryParam("date", date)
                        .queryParamIfPresent("departure", optionalValue(departure))
                        .queryParamIfPresent("arrival", optionalValue(arrival))
                        .queryParamIfPresent("airline", optionalValue(airline))
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<FlightInventoryAdminRowDto>>() {})
                .block();

        return ResponseEntity.ok(result == null ? Collections.emptyList() : result);
    }

    @ResponseBody
    @PutMapping("/{flightId}")
    public ResponseEntity<String> saveInventory(
            @PathVariable("flightId") Long flightId,
            @RequestBody FlightInventorySaveRequest request
    ) {
        String result = webClient.put()
                .uri("/flight-inventories/{flightId}", flightId)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return ResponseEntity.ok(result == null ? "저장 완료" : result);
    }

    @ResponseBody
    @PostMapping("/initialize")
    public ResponseEntity<FlightInventoryBulkResultDto> bulkInitialize(
            @RequestBody FlightInventoryBulkCreateRequest request
    ) {
        FlightInventoryBulkResultDto result = webClient.post()
                .uri("/flight-inventories/initialize")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FlightInventoryBulkResultDto.class)
                .block();

        return ResponseEntity.ok(result);
    }

    @ResponseBody
    @PutMapping("/bulk")
    public ResponseEntity<FlightInventoryBulkResultDto> bulkUpdate(
            @RequestBody FlightInventoryBulkUpdateRequest request
    ) {
        FlightInventoryBulkResultDto result = webClient.put()
                .uri("/flight-inventories/bulk")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FlightInventoryBulkResultDto.class)
                .block();

        return ResponseEntity.ok(result);
    }

    private Optional<String> optionalValue(String value) {
        return (value == null || value.isBlank())
                ? Optional.empty()
                : Optional.of(value);
    }
}