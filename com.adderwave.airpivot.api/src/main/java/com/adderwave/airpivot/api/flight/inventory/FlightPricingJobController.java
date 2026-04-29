package com.adderwave.airpivot.api.flight.inventory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.api.flight.airline.AirlineMasterSeedService;
import com.adderwave.airpivot.api.flight.fare.AutoRouteFareBatchService;
import com.adderwave.airpivot.api.flight.pricing.MarginPolicyTemplateService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/flight-pricing-jobs")
@RequiredArgsConstructor
public class FlightPricingJobController {

    private final AirlineMasterSeedService airlineMasterSeedService;
    private final AutoRouteFareBatchService autoRouteFareBatchService;
    private final MarginPolicyTemplateService marginPolicyTemplateService;

    @PostMapping("/{jobName}")
    public ResponseEntity<String> runJob(@PathVariable("jobName") String jobName) {
        switch (jobName) {
            case "sync-airlines":
                airlineMasterSeedService.seedKnownAirlines();
                airlineMasterSeedService.syncUnknownAirlinesFromSchedule();
                return ResponseEntity.ok("airline-master / airline-alias 동기화 완료");

            case "sync-route-fares":
                int fareInserted = autoRouteFareBatchService.syncMissingRouteFares();
                return ResponseEntity.ok("flight-route-fares 자동 생성 완료: " + fareInserted + "건");

            case "sync-policies":
                int policyInserted = marginPolicyTemplateService.syncMissingPolicies();
                return ResponseEntity.ok("flight-margin-policies 기본 템플릿 생성 완료: " + policyInserted + "건");

            case "sync-all":
                airlineMasterSeedService.seedKnownAirlines();
                airlineMasterSeedService.syncUnknownAirlinesFromSchedule();

                int insertedFares = autoRouteFareBatchService.syncMissingRouteFares();
                int insertedPolicies = marginPolicyTemplateService.syncMissingPolicies();

                return ResponseEntity.ok(
                        "전체 동기화 완료 / 원가 자동 생성: " + insertedFares + "건 / 정책 자동 생성: " + insertedPolicies + "건"
                );

            default:
                return ResponseEntity.badRequest().body("지원하지 않는 작업입니다.");
        }
    }
}