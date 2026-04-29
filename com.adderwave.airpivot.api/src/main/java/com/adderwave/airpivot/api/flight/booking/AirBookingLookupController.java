package com.adderwave.airpivot.api.flight.booking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/air-bookings")
@RequiredArgsConstructor
public class AirBookingLookupController {

    private final AirBookingLookupService airBookingLookupService;

    @GetMapping("/lookup")
    public AirBookingDetailResponse lookup(
            @RequestParam("bookingCode") String bookingCode,
            @RequestParam("phone") String phone
    ) {
        return airBookingLookupService.lookupByBookingCodeAndPhone(bookingCode, phone);
    }

    @GetMapping("/find")
    public List<AirBookingLookupListResponse> find(
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("email") String email
    ) {
        return airBookingLookupService.findBookings(name, phone, email);
    }

    @PostMapping("/guest-cancel")
    public Map<String, String> guestCancel(@RequestBody AirBookingGuestCancelRequest request) {
        airBookingLookupService.cancelByBookingCodeAndPhone(
                request.getBookingCode(),
                request.getPhone()
        );

        Map<String, String> result = new LinkedHashMap<>();
        result.put("result", "ok");
        result.put("message", "예약 취소 완료");
        return result;
    }
}