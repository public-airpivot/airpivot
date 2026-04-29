package com.adderwave.airpivot.user.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.adderwave.airpivot.user.dto.Estimate;
import com.adderwave.airpivot.user.service.EstimateService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/estimate")
@CrossOrigin(origins = "*")
public class AdminEstimateController {

    private final EstimateService estimateService;

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getEstimateList(
            @RequestParam(name = "type", defaultValue = "") String type,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {

        if (page < 1) page = 1;
        if (size < 1) size = 10;

        int totalCount = estimateService.getAdminCount(type, keyword);
        int totalPage = (int) Math.ceil(totalCount / (double) size);
        if (totalPage == 0) totalPage = 1;
        if (page > totalPage) page = totalPage;

        List<Estimate> list = totalCount > 0
                ? estimateService.getAdminList(type, keyword, page, size)
                : Collections.emptyList();

        int blockSize = 5;
        int startPage = ((page - 1) / blockSize) * blockSize + 1;
        int endPage = Math.min(startPage + blockSize - 1, totalPage);

        boolean hasPrev = startPage > 1;
        boolean hasNext = endPage < totalPage;

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("totalCount", totalCount);
        result.put("currentPage", page);
        result.put("pageSize", size);
        result.put("totalPage", totalPage);
        result.put("startPage", startPage);
        result.put("endPage", endPage);
        result.put("hasPrev", hasPrev);
        result.put("hasNext", hasNext);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{estimateNo}")
    public ResponseEntity<?> getEstimateDetail(@PathVariable("estimateNo") Long estimateNo) {
        Estimate estimate = estimateService.getDetail(estimateNo);

        if (estimate == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("result", "해당 견적 요청이 존재하지 않습니다."));
        }

        return ResponseEntity.ok(estimate);
    }

    // 수정: POST로 변경
    @PostMapping("/{estimateNo}/update")
    public ResponseEntity<Map<String, String>> updateEstimate(
            @PathVariable("estimateNo") Long estimateNo,
            @RequestBody Estimate estimate) {

        estimate.setEstimateNo(estimateNo);

        boolean updated = estimateService.updateAdminStatus(estimate);

        if (!updated) {
            return ResponseEntity.status(404)
                    .body(Map.of("result", "수정할 견적 요청이 존재하지 않습니다."));
        }

        return ResponseEntity.ok(Map.of("result", "견적 요청 정보가 수정되었습니다."));
    }

    // 삭제: POST로 변경
    @PostMapping("/{estimateNo}/delete")
    public ResponseEntity<Map<String, String>> deleteEstimate(
            @PathVariable("estimateNo") Long estimateNo) {

        boolean deleted = estimateService.deleteEstimate(estimateNo);

        if (!deleted) {
            return ResponseEntity.status(404)
                    .body(Map.of("result", "삭제할 견적 요청이 존재하지 않습니다."));
        }

        return ResponseEntity.ok(Map.of("result", "견적 요청이 삭제되었습니다."));
    }
}