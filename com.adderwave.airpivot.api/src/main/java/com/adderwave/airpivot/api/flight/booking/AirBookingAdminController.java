package com.adderwave.airpivot.api.flight.booking;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/air-bookings")
@RequiredArgsConstructor
public class AirBookingAdminController {

    private final AirBookingAdminService airBookingAdminService;
    private final AirBookingService airBookingService;

    @GetMapping
    public List<AirBookingAdminListRowResponse> searchBookings(
            @RequestParam(value = "bookingCode", required = false) String bookingCode,
            @RequestParam(value = "memberId", required = false) String memberId,
            @RequestParam(value = "bookingStatus", required = false) String bookingStatus,
            @RequestParam(value = "fromDate", required = false) String fromDate,
            @RequestParam(value = "toDate", required = false) String toDate,
            @RequestParam(value = "limit", defaultValue = "100") int limit
    ) {
        return airBookingAdminService.searchBookings(
                bookingCode,
                memberId,
                bookingStatus,
                fromDate,
                toDate,
                limit
        );
    }

    @GetMapping("/{bookingCode}")
    public AirBookingAdminDetailResponse getBookingDetail(
            @PathVariable("bookingCode") String bookingCode
    ) {
        return airBookingAdminService.getBookingDetail(bookingCode);
    }

    @PostMapping("/{bookingCode}/confirm")
    public String confirmBooking(
            @PathVariable("bookingCode") String bookingCode
    ) {
        airBookingService.confirmBooking(bookingCode);
        return "관리자 예약 확정 완료";
    }

    @PostMapping("/{bookingCode}/cancel")
    public String cancelBooking(
            @PathVariable("bookingCode") String bookingCode
    ) {
        airBookingAdminService.cancelBookingByAdmin(bookingCode);
        return "관리자 예약 취소 완료";
    }
}