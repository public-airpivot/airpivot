package com.adderwave.airpivot.user.controller;

import com.adderwave.airpivot.user.dto.ProductDeparture;
import com.adderwave.airpivot.user.service.ProductDepartureService;
import com.adderwave.airpivot.user.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProductDepartureController {

    private final ProductDepartureService service;
    private final ProductService productService;

    @GetMapping("/products/{productId}/departures")
    public ResponseEntity<List<Map<String, Object>>> list(@PathVariable("productId") Long productId) {
        if (productService.get(productId) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(service.getByProductId(productId).stream().map(this::toMap).toList());
    }

    @PutMapping("/products/{productId}/departures")
    public ResponseEntity<Map<String, String>> save(
            @PathVariable("productId") Long productId,
            @RequestBody List<Map<String, String>> departures) {
        service.saveDepartures(productId, departures);
        return ResponseEntity.ok(Map.of("result", "출발일정 저장 완료"));
    }

    /** 좌석 예약 — count만큼 차감. 만석 시 자동 매진 전환. */
    @PostMapping("/departures/{departureId}/reserve")
    public ResponseEntity<Map<String, Object>> reserve(
            @PathVariable("departureId") Long departureId,
            @RequestBody Map<String, Integer> body) {
        int count = body.getOrDefault("count", 1);
        if (count < 1) throw new IllegalArgumentException("count는 1 이상이어야 합니다.");
        // 상품 판매 가능 상태 검증
        var dep = service.getById(departureId);
        if (dep == null) return ResponseEntity.badRequest().body(Map.of("error", "존재하지 않는 출발일입니다."));
        var product = productService.get(dep.getProductId());
        if (product == null || !"판매중".equals(product.getStatus()) || !"Y".equals(product.getVisible()))
            return ResponseEntity.badRequest().body(Map.of("error", "판매중이 아닌 상품은 예약할 수 없습니다."));
        // 좌석 차감
        boolean ok = service.reserveSeats(departureId, count);
        if (!ok) return ResponseEntity.badRequest().body(Map.of("error", "잔여석이 부족합니다."));
        dep = service.getById(departureId);
        productService.checkAndMarkSoldOut(dep.getProductId());
        return ResponseEntity.ok(Map.of("result", "예약 완료", "departure", toMap(dep)));
    }

    /** 좌석 복원 (예약 취소) — count만큼 복원. 매진→예약가능 자동 전환. */
    @PostMapping("/departures/{departureId}/cancel")
    public ResponseEntity<Map<String, Object>> cancel(
            @PathVariable("departureId") Long departureId,
            @RequestBody Map<String, Integer> body) {
        int count = body.getOrDefault("count", 1);
        if (count < 1) throw new IllegalArgumentException("count는 1 이상이어야 합니다.");
        boolean ok = service.cancelReserveSeats(departureId, count);
        if (!ok) return ResponseEntity.badRequest().body(Map.of("error", "취소할 예약이 없습니다."));
        return ResponseEntity.ok(Map.of("result", "예약 취소 완료", "departure", toMap(service.getById(departureId))));
    }

    private Map<String, Object> toMap(ProductDeparture d) {
        Map<String, Object> map = new HashMap<>();
        map.put("departure_id", d.getDepartureId());
        map.put("product_id", d.getProductId());
        map.put("departure_date", d.getDepartureDate() != null ? d.getDepartureDate().toString() : null);
        map.put("departure_time", d.getDepartureTime());
        map.put("status", d.getStatus());
        map.put("min_seats", d.getMinSeats());
        map.put("max_seats", d.getMaxSeats());
        map.put("reserved_seats", d.getReservedSeats());
        map.put("remaining_seats", d.getMaxSeats() != null && d.getReservedSeats() != null
                ? d.getMaxSeats() - d.getReservedSeats() : null);
        return map;
    }
}
