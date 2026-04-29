package com.adderwave.airpivot.api.flight.booking;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirBookingExpiryService {

    private final AirBookingRepository airBookingRepository;
    private final AirBookingService airBookingService;

    public AirBookingExpireJobResult expireExpiredHeldBookings(int batchSize) {
        LocalDateTime now = LocalDateTime.now();

        List<String> bookingCodes = airBookingRepository.findExpiredHeldBookingCodes(
                now,
                PageRequest.of(0, batchSize)
        );

        int successCount = 0;
        int failCount = 0;
        List<String> failedBookingCodes = new ArrayList<>();

        for (String bookingCode : bookingCodes) {
            try {
                airBookingService.expireBooking(bookingCode);
                successCount++;
            } catch (Exception e) {
                failCount++;
                failedBookingCodes.add(bookingCode);
                System.err.println("[AIR-BOOKING-EXPIRE] 실패 bookingCode=" + bookingCode + ", error=" + e.getMessage());
            }
        }

        String message;
        if (bookingCodes.isEmpty()) {
            message = "만료 대상 HELD 예약이 없습니다.";
        } else {
            message = "만료 처리 완료";
        }

        return new AirBookingExpireJobResult(
                now,
                bookingCodes.size(),
                successCount,
                failCount,
                failedBookingCodes,
                message
        );
    }
}