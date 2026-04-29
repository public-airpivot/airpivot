package com.adderwave.airpivot.api.flight.booking;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirBookingLookupService {

    private final AirBookingRepository airBookingRepository;
    private final AirBookingService airBookingService;

    @Transactional(readOnly = true)
    public AirBookingDetailResponse lookupByBookingCodeAndPhone(String bookingCode, String phone) {
        String normalizedBookingCode = normalizeRequired(bookingCode, "예약번호를 입력해주세요.");
        String normalizedPhone = normalizeRequired(phone, "전화번호를 입력해주세요.");

        AirBooking booking = airBookingRepository.findByBookingCodeAndBookerPhone(
                        normalizedBookingCode,
                        normalizedPhone
                )
                .orElseThrow(() -> new IllegalArgumentException("예약번호 또는 전화번호가 일치하지 않습니다."));

        return airBookingService.getBookingDetail(booking.getBookingCode());
    }

    @Transactional(readOnly = true)
    public List<AirBookingLookupListResponse> findBookings(String name, String phone, String email) {
        String normalizedName = normalizeRequired(name, "이름을 입력해주세요.");
        String normalizedPhone = normalizeRequired(phone, "전화번호를 입력해주세요.");
        String normalizedEmail = normalizeRequired(email, "이메일을 입력해주세요.");

        return airBookingRepository.findByBookerNameAndBookerPhoneAndBookerEmailOrderByCreatedAtDesc(
                        normalizedName,
                        normalizedPhone,
                        normalizedEmail
                )
                .stream()
                .map(booking -> new AirBookingLookupListResponse(
                        booking.getBookingCode(),
                        booking.getTripType(),
                        booking.getBookingStatus(),
                        booking.getTotalPrice(),
                        booking.getCreatedAt(),
                        booking.getHoldExpiresAt()
                ))
                .toList();
    }

    @Transactional
    public void cancelByBookingCodeAndPhone(String bookingCode, String phone) {
        String normalizedBookingCode = normalizeRequired(bookingCode, "예약번호를 입력해주세요.");
        String normalizedPhone = normalizeRequired(phone, "전화번호를 입력해주세요.");

        AirBooking booking = airBookingRepository.findByBookingCodeAndBookerPhone(
                        normalizedBookingCode,
                        normalizedPhone
                )
                .orElseThrow(() -> new IllegalArgumentException("예약번호 또는 전화번호가 일치하지 않습니다."));

        String status = booking.getBookingStatus();
        if (!"HELD".equals(status) && !"CONFIRMED".equals(status)) {
            throw new IllegalStateException("현재 상태에서는 취소할 수 없습니다. 현재 상태: " + status);
        }

        airBookingService.cancelBooking(booking.getBookingCode());
    }

    private String normalizeRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}