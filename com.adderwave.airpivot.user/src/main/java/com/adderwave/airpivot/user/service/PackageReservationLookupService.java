package com.adderwave.airpivot.user.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.user.dto.PackageReservation;
import com.adderwave.airpivot.user.dto.PackageReservationLookupDetailResponse;
import com.adderwave.airpivot.user.dto.PackageReservationLookupListResponse;
import com.adderwave.airpivot.user.dto.PackageReservationTravelerResponse;
import com.adderwave.airpivot.user.mapper.PackageReservationLookupMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PackageReservationLookupService {

    private final PackageReservationLookupMapper lookupMapper;
    private final PackageReservationService packageReservationService;

    @Transactional(readOnly = true)
    public PackageReservationLookupDetailResponse lookupByReservationCodeAndPhone(
            String reservationCode,
            String phone
    ) {
        String normalizedReservationCode = normalizeRequired(reservationCode, "예약번호를 입력해주세요.");
        String normalizedPhone = normalizePhone(phone);

        PackageReservation reservation = lookupMapper.findByReservationCodeAndReserverPhone(
                normalizedReservationCode,
                normalizedPhone
        );

        if (reservation == null) {
            throw new IllegalArgumentException("예약번호 또는 전화번호가 일치하지 않습니다.");
        }

        PackageReservationLookupDetailResponse detail =
                lookupMapper.findLookupDetailByReservationId(reservation.getReservationId());

        if (detail == null) {
            throw new IllegalArgumentException("예약 상세 정보를 찾을 수 없습니다.");
        }

        List<PackageReservationTravelerResponse> travelers =
                lookupMapper.findTravelersByReservationId(reservation.getReservationId());

        detail.setTravelers(travelers);
        return detail;
    }

    @Transactional(readOnly = true)
    public List<PackageReservationLookupListResponse> findReservations(
            String name,
            String phone,
            String email
    ) {
        String normalizedName = normalizeRequired(name, "이름을 입력해주세요.");
        String normalizedPhone = normalizePhone(phone);
        String normalizedEmail = normalizeRequired(email, "이메일을 입력해주세요.");

        return lookupMapper.findByReserverInfo(
                normalizedName,
                normalizedPhone,
                normalizedEmail
        );
    }

    @Transactional
    public void cancelByReservationCodeAndPhone(String reservationCode, String phone) {
        String normalizedReservationCode = normalizeRequired(reservationCode, "예약번호를 입력해주세요.");
        String normalizedPhone = normalizePhone(phone);

        PackageReservation reservation = lookupMapper.findByReservationCodeAndReserverPhone(
                normalizedReservationCode,
                normalizedPhone
        );

        if (reservation == null) {
            throw new IllegalArgumentException("예약번호 또는 전화번호가 일치하지 않습니다.");
        }

        boolean success = packageReservationService.cancelByUser(
                reservation.getReservationId(),
                reservation.getMemberId()
        );

        if (!success) {
            throw new IllegalStateException("예약 취소에 실패했습니다.");
        }
    }

    private String normalizeRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String normalizePhone(String value) {
        return normalizeRequired(value, "전화번호를 입력해주세요.")
                .replaceAll("[^0-9]", "");
    }
}