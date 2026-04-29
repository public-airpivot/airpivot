package com.adderwave.airpivot.user.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adderwave.airpivot.user.dto.PackageReservationCreateRequest;
import com.adderwave.airpivot.user.service.PackageReservationService;

import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/package-reservations")
@RequiredArgsConstructor
public class PackageReservationApiController {

    private final PackageReservationService service;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createReservation(
            @RequestBody PackageReservationCreateRequest request) {

        String memberId = request.getMemberId();

        Map<String, Object> result = service.createReservationHold(memberId, request);
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<?> getReservationDetail(
            @PathVariable("reservationId") Long reservationId,
            @RequestParam(name = "memberId", required = false) String memberId) {

        Map<String, Object> detail = service.getReservationDetail(reservationId, memberId, false);
        return detail == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(detail);
    }

    @PostMapping("/{reservationId}/payment")
    public ResponseEntity<?> confirmPayment(
            @PathVariable("reservationId") Long reservationId,
            @RequestBody(required = false) Map<String, Object> body) {

        String memberId = extractMemberId(body);

        boolean success = service.confirmPayment(reservationId, memberId, false);
        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "result", "결제가 완료되었습니다.",
                "reservation_id", reservationId
        ));
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<?> cancelReservation(
            @PathVariable("reservationId") Long reservationId,
            @RequestBody(required = false) Map<String, Object> body) {

        String memberId = extractMemberId(body);

        boolean success = service.cancelByUser(reservationId, memberId);
        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "result", "예약이 취소되었습니다.",
                "reservation_id", reservationId
        ));
    }
    
    @GetMapping("/{reservationId}/view")
    public ResponseEntity<?> getReservationView(
            @PathVariable("reservationId") Long reservationId,
            @RequestParam(name = "memberId", required = false) String memberId) {

        Map<String, Object> detail = service.getReservationView(reservationId, memberId, false);
        return detail == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(detail);
    }
    

    private String extractMemberId(Map<String, Object> body) {
        if (body == null) {
            return null;
        }

        Object memberId = body.get("memberId");
        return memberId == null ? null : memberId.toString();
    }
}
