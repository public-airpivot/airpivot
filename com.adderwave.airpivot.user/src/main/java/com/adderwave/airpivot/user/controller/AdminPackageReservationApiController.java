package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.adderwave.airpivot.user.service.PackageReservationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/package-reservations")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminPackageReservationApiController {

    private final PackageReservationService service;


    @GetMapping
    public ResponseEntity<Map<String, Object>> getReservationPage(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "searchType", required = false) String searchType,
            @RequestParam(name = "searchKeyword", required = false) String searchKeyword) {

        return ResponseEntity.ok(service.getAdminReservationPage(page, size, status, searchType, searchKeyword));
    }

    
    @GetMapping("/{reservationId}")
    public ResponseEntity<?> getReservationDetail(@PathVariable("reservationId") Long reservationId) {
        Map<String, Object> detail = service.getReservationDetail(reservationId, "ADMIN", true);
        return detail == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(detail);
    }
    
    
    @PutMapping("/{reservationId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable("reservationId") Long reservationId,
                                          @RequestBody PackageReservationAdminActionRequest request) {

        boolean success = service.adminUpdateStatus(reservationId, request.getReservationStatus());
        return success ? ResponseEntity.ok(Map.of("result", "상태가 변경되었습니다.", "reservation_id", reservationId)) : ResponseEntity.notFound().build();
    }
    
    
    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<?> cancelReservation(@PathVariable("reservationId") Long reservationId,
                                               @RequestBody(required = false) PackageReservationAdminActionRequest request) {

        String cancelReason = request == null ? null : request.getCancelReason();
        boolean success = service.adminCancelReservation(reservationId, cancelReason);
        return success ? ResponseEntity.ok(Map.of("result", "관리자 취소가 완료되었습니다.", "reservation_id", reservationId)) : ResponseEntity.notFound().build();
    }
}