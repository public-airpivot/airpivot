package com.adderwave.airpivot.user.controller;

import java.util.Map;

import com.adderwave.airpivot.user.dto.Estimate;
import com.adderwave.airpivot.user.service.EstimateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping("/estimate")
public class EstimateController {

    private final EstimateService estimateService;

    @PostMapping("/request")
    public ResponseEntity<Map<String, String>> requestEstimate(@RequestBody Estimate estimate) {
        estimateService.registerEstimate(estimate);
        return ResponseEntity.status(201)
                .body(Map.of("result", "견적 요청이 성공적으로 접수되었습니다."));
    }
}