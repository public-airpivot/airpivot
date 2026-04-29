package com.adderwave.airpivot.api.flight.route;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RouteMasterService {

    private final RouteMasterRepository routemaster;

    private static final Set<String> KOREA_AIRPORT_CODES = Set.of(
            "ICN", "GMP", "PUS", "CJU", "TAE", "CJJ", "KWJ", "USN", "MWX", "YNY", "RSU", "HIN", "KPO"
    );

    private static final Map<String, String> AIRPORT_ZONE_MAP = Map.ofEntries(
            Map.entry("ICN", "Asia/Seoul"),
            Map.entry("GMP", "Asia/Seoul"),
            Map.entry("PUS", "Asia/Seoul"),
            Map.entry("CJU", "Asia/Seoul"),
            Map.entry("TAE", "Asia/Seoul"),
            Map.entry("CJJ", "Asia/Seoul"),
            Map.entry("KWJ", "Asia/Seoul"),
            Map.entry("USN", "Asia/Seoul"),
            Map.entry("MWX", "Asia/Seoul"),
            Map.entry("YNY", "Asia/Seoul"),
            Map.entry("RSU", "Asia/Seoul"),
            Map.entry("HIN", "Asia/Seoul"),
            Map.entry("KPO", "Asia/Seoul"),

            Map.entry("FUK", "Asia/Tokyo"),
            Map.entry("KIX", "Asia/Tokyo"),
            Map.entry("NRT", "Asia/Tokyo"),
            Map.entry("HND", "Asia/Tokyo"),
            Map.entry("TSA", "Asia/Taipei"),
            Map.entry("TPE", "Asia/Taipei"),
            Map.entry("HKG", "Asia/Hong_Kong"),
            Map.entry("PEK", "Asia/Shanghai"),
            Map.entry("BKK", "Asia/Bangkok"),
            Map.entry("SGN", "Asia/Ho_Chi_Minh"),
            Map.entry("DAD", "Asia/Ho_Chi_Minh"),
            Map.entry("CDG", "Europe/Paris"),
            Map.entry("JFK", "America/New_York"),
            Map.entry("LAX", "America/Los_Angeles")
    );

    public RouteMaster getOrSaveQurantineRoute(String depCode, String arrCode) {
        return routemaster.findByDepAirportAndArrAirport(depCode, arrCode)
                .orElseGet(() -> {
                    System.out.println("미확인 노선 발견! 자동 적재 및 격리: " + depCode + " -> " + arrCode);

                    RouteMaster newRoute = new RouteMaster();
                    newRoute.setDepAirport(depCode);
                    newRoute.setArrAirport(arrCode);
                    newRoute.setDurationMinutes(0);
                    newRoute.setDepZoneId(resolveZoneId(depCode));
                    newRoute.setArrZoneId(resolveZoneId(arrCode));
                    newRoute.setVerified(false);

                    return routemaster.save(newRoute);
                });
    }

    public String resolveZoneId(String airportCode) {
        if (airportCode == null || airportCode.isBlank()) {
            return "UTC";
        }
        return AIRPORT_ZONE_MAP.getOrDefault(airportCode.trim(), KOREA_AIRPORT_CODES.contains(airportCode.trim()) ? "Asia/Seoul" : "UTC");
    }

    public boolean isDomestic(String depCode, String arrCode) {
        return KOREA_AIRPORT_CODES.contains(depCode) && KOREA_AIRPORT_CODES.contains(arrCode);
    }
}