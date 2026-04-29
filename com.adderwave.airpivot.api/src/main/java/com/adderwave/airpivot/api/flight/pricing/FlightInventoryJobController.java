package com.adderwave.airpivot.api.flight.pricing;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.api.flight.inventory.FlightInventorySyncService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/flight-inventory-jobs")
@RequiredArgsConstructor
public class FlightInventoryJobController {

    private final FlightInventorySyncService flightInventorySyncService;

    @GetMapping("/ensure-by-date")
    public Map<String, Object> ensureByDate(@RequestParam("date") String date) {
        int created = flightInventorySyncService.ensureInventoriesByDate(LocalDate.parse(date));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("date", date);
        result.put("createdCount", created);
        result.put("message", "해당 날짜 누락 재고 자동 생성 완료");
        return result;
    }

    @GetMapping("/backfill")
    public Map<String, Object> backfill(
            @RequestParam("from") String from,
            @RequestParam("to") String to
    ) {
        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);

        int created = flightInventorySyncService.ensureInventoriesBetween(fromDate, toDate);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("from", from);
        result.put("to", to);
        result.put("createdCount", created);
        result.put("message", "기간 내 누락 재고 백필 완료");
        return result;
    }

    @GetMapping("/backfill-all")
    public Map<String, Object> backfillAll() {
        int created = flightInventorySyncService.backfillAllCurrentSchedules();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("createdCount", created);
        result.put("message", "현재 flight_schedule 전체 누락 재고 백필 완료");
        return result;
    }
}