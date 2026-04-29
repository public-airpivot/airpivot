package com.adderwave.airpivot.api.flight.booking;

import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/air-bookings")
@RequiredArgsConstructor
public class AirBookingController {

    private final AirBookingService airBookingService;

    @PostMapping("/hold")
    public AirBookingHoldResponse hold(@RequestBody AirBookingHoldRequest request) {
        return airBookingService.createHold(request);
    }

    @GetMapping("/{bookingCode}")
    public AirBookingDetailResponse detail(@PathVariable("bookingCode") String bookingCode) {
        return airBookingService.getBookingDetail(bookingCode);
    }

    @PutMapping("/{bookingCode}/reserve-info")
    public String saveReserveInfo(
            @PathVariable("bookingCode") String bookingCode,
            @RequestBody AirBookingReserveInfoRequest request
    ) {
        airBookingService.saveReserveInfo(bookingCode, request);
        return "예약 정보 저장 완료";
    }

    @PostMapping("/{bookingCode}/confirm")
    public String confirm(@PathVariable("bookingCode") String bookingCode) {
        airBookingService.confirmBooking(bookingCode);
        return "예약 확정 완료";
    }

    @PostMapping("/{bookingCode}/cancel")
    public String cancel(@PathVariable("bookingCode") String bookingCode) {
        airBookingService.cancelBooking(bookingCode);
        return "예약 취소 완료";
    }

    @PostMapping("/{bookingCode}/expire")
    public String expire(@PathVariable("bookingCode") String bookingCode) {
        airBookingService.expireBooking(bookingCode);
        return "홀드 만료 처리 완료";
    }
}