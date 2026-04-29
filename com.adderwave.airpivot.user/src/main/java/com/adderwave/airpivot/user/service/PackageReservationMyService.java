package com.adderwave.airpivot.user.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.user.dto.PackageReservationLookupDetailResponse;
import com.adderwave.airpivot.user.dto.PackageReservationMyListResponse;
import com.adderwave.airpivot.user.dto.PackageReservationTravelerResponse;
import com.adderwave.airpivot.user.mapper.PackageReservationMyMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PackageReservationMyService {

    private final PackageReservationMyMapper packageReservationMyMapper;
    private final PackageReservationService packageReservationService;

    @Transactional(readOnly = true)
    public List<PackageReservationMyListResponse> getMyReservations(String memberId) {
        String normalizedMemberId = normalizeMemberId(memberId);
        return packageReservationMyMapper.findMyReservations(normalizedMemberId);
    }

    @Transactional(readOnly = true)
    public PackageReservationLookupDetailResponse getMyReservationDetail(Long reservationId, String memberId) {
        String normalizedMemberId = normalizeMemberId(memberId);

        if (reservationId == null) {
            throw new IllegalArgumentException("예약번호가 올바르지 않습니다.");
        }

        PackageReservationLookupDetailResponse detail =
                packageReservationMyMapper.findMyReservationDetail(reservationId, normalizedMemberId);

        if (detail == null) {
            return null;
        }

        List<PackageReservationTravelerResponse> travelers =
                packageReservationMyMapper.findMyTravelers(reservationId, normalizedMemberId);

        detail.setTravelers(travelers);
        return detail;
    }

    @Transactional
    public boolean cancelMyReservation(Long reservationId, String memberId) {
        String normalizedMemberId = normalizeMemberId(memberId);

        if (reservationId == null) {
            throw new IllegalArgumentException("예약번호가 올바르지 않습니다.");
        }

        return packageReservationService.cancelByUser(reservationId, normalizedMemberId);
    }

    private String normalizeMemberId(String memberId) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("로그인 정보가 없습니다.");
        }
        return memberId.trim();
    }
}