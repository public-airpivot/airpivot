package com.adderwave.airpivot.user.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.adderwave.airpivot.user.dto.PackageReservationLookupDetailResponse;
import com.adderwave.airpivot.user.dto.PackageReservationMyListResponse;
import com.adderwave.airpivot.user.service.PackageReservationMyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/package-reservations/member")
@RequiredArgsConstructor
public class PackageReservationMyApiController {

    private final PackageReservationMyService packageReservationMyService;

    @GetMapping("/{memberId}")
    public ResponseEntity<List<PackageReservationMyListResponse>> getMyReservations(
            @PathVariable("memberId") String memberId
    ) {
        return ResponseEntity.ok(packageReservationMyService.getMyReservations(memberId));
    }

    @GetMapping("/{memberId}/{reservationId}")
    public ResponseEntity<?> getMyReservationDetail(
            @PathVariable("memberId") String memberId,
            @PathVariable("reservationId") Long reservationId
    ) {
        PackageReservationLookupDetailResponse detail =
                packageReservationMyService.getMyReservationDetail(reservationId, memberId);

        return detail == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(detail);
    }

    @PostMapping("/{memberId}/{reservationId}/cancel")
    public ResponseEntity<?> cancelMyReservation(
            @PathVariable("memberId") String memberId,
            @PathVariable("reservationId") Long reservationId
    ) {
        boolean success = packageReservationMyService.cancelMyReservation(reservationId, memberId);

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "result", "예약이 취소되었습니다.",
                "reservationId", reservationId
        ));
    }
}