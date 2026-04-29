package com.adderwave.airpivot.api.flight.pricing;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.api.flight.airline.AirlineMasterSeedService;
import com.adderwave.airpivot.api.flight.fare.AutoRouteFareBatchService;

import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/admin/pricing/batch")
@RequiredArgsConstructor
public class PricingBatchController {

    private final AirlineMasterSeedService airlineMasterSeedService;
    private final AutoRouteFareBatchService autoRouteFareBatchService;
    private final MarginPolicyTemplateService marginPolicyTemplateService;

    @GetMapping("/sync-airlines")
    public ResponseEntity<String> syncAirlines() {
        airlineMasterSeedService.seedKnownAirlines();
        airlineMasterSeedService.syncUnknownAirlinesFromSchedule();
        return ResponseEntity.ok("airline_master / airline_alias 동기화 완료");
    }

    @GetMapping("/sync-route-fares")
    public ResponseEntity<String> syncRouteFares() {
        int inserted = autoRouteFareBatchService.syncMissingRouteFares();
        return ResponseEntity.ok("air_route_fare 자동 생성 완료: " + inserted + "건");
    }

    @GetMapping("/sync-policies")
    public ResponseEntity<String> syncPolicies() {
        int inserted = marginPolicyTemplateService.syncMissingPolicies();
        return ResponseEntity.ok("air_margin_policy 기본 템플릿 생성 완료: " + inserted + "건");
    }

    @GetMapping("/sync-all")
    public ResponseEntity<String> syncAll() {
        airlineMasterSeedService.seedKnownAirlines();
        airlineMasterSeedService.syncUnknownAirlinesFromSchedule();

        int fareInserted = autoRouteFareBatchService.syncMissingRouteFares();
        int policyInserted = marginPolicyTemplateService.syncMissingPolicies();

        return ResponseEntity.ok(
                "전체 동기화 완료 / 원가 자동 생성: " + fareInserted + "건 / 정책 자동 생성: " + policyInserted + "건"
        );
    }
}