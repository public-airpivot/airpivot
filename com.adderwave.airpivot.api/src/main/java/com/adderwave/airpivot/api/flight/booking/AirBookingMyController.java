package com.adderwave.airpivot.api.flight.booking;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/air-bookings/member")
@RequiredArgsConstructor
public class AirBookingMyController {

    private final AirBookingMyService airBookingMyService;

    @GetMapping("/{memberId}")
    public ResponseEntity<?> getMyBookings(
            @PathVariable("memberId") String memberId
    ) {
        try {
            List<AirBookingMyListResponse> result = airBookingMyService.getMyBookings(memberId);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{memberId}/{bookingCode}")
    public ResponseEntity<?> getMyBookingDetail(
            @PathVariable("memberId") String memberId,
            @PathVariable("bookingCode") String bookingCode
    ) {
        try {
            AirBookingDetailResponse result = airBookingMyService.getMyBookingDetail(memberId, bookingCode);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{memberId}/{bookingCode}/cancel")
    public ResponseEntity<?> cancelMyBooking(
            @PathVariable("memberId") String memberId,
            @PathVariable("bookingCode") String bookingCode
    ) {
        try {
            airBookingMyService.cancelMyBooking(memberId, bookingCode);
            return ResponseEntity.ok(Map.of("result", "예약 취소 완료"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}