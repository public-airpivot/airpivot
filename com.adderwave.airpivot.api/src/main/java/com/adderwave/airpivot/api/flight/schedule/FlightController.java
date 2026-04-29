package com.adderwave.airpivot.api.flight.schedule;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flight")
@RequiredArgsConstructor
public class FlightController {

    private final KacFlightService kacSyncService;
    private final IiacFlightService iiacSyncService;

    // --- 한국공항공사 (KAC) ---
    @GetMapping("/sync/kac/domestic")
    public ResponseEntity<String> syncKacDomestic(@RequestParam("schDate") String schDate, @RequestParam("dep") String dep, @RequestParam("arr") String arr) {
        kacSyncService.syncDomesticFlights(schDate, dep, arr);
        return ResponseEntity.ok("[KAC] 국내선 스케줄 적재 완료");
    }

    @GetMapping("/sync/kac/international")
    public ResponseEntity<String> syncKacInternational(@RequestParam("schDate") String schDate, @RequestParam("dep") String dep, @RequestParam("arr") String arr) {
        kacSyncService.syncInternationalFlights(schDate, dep, arr);
        return ResponseEntity.ok("[KAC] 국제선 스케줄 적재 완료");
    }

    // --- 인천국제공항공사 (IIAC) ---
    @GetMapping("/sync/iiac/departures")
    public ResponseEntity<String> syncIiacDepartures() {
        iiacSyncService.syncDepartures();
        return ResponseEntity.ok("[IIAC] 인천 출발편 스케줄 적재 완료");
    }

    @GetMapping("/sync/iiac/arrivals")
    public ResponseEntity<String> syncIiacArrivals() {
        iiacSyncService.syncArrivals();
        return ResponseEntity.ok("[IIAC] 인천 도착편 스케줄 적재 완료");
    }
}